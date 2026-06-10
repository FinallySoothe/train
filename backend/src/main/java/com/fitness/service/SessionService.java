package com.fitness.service;

import com.fitness.common.BizException;
import com.fitness.dto.Dtos.*;
import com.fitness.entity.*;
import com.fitness.repository.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final WorkoutSessionRepository sessionRepo;
    private final WorkoutSetLogRepository setLogRepo;
    private final ExerciseRepository exerciseRepo;

    /** 结算过期任务 + 惰性生成本周任务 + 自动顺延已过期的待办，返回指定周的全部任务 */
    @Transactional
    public List<WorkoutSession> settleAndPrepareWeek(LocalDate today) {
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        // 跨周仍未完成的任务记为 MISSED（惰性结算，无需定时器）
        List<WorkoutSession> expired = sessionRepo.findByStatusAndWeekStartBefore(SessionStatus.PENDING, weekStart);
        expired.forEach(s -> s.setStatus(SessionStatus.MISSED));
        sessionRepo.saveAll(expired);

        List<WorkoutSession> sessions = sessionRepo.findByWeekStartOrderByScheduledDate(weekStart);
        if (sessions.isEmpty()) {
            for (DayType dayType : DayType.values()) {
                WorkoutSession s = new WorkoutSession();
                s.setWeekStart(weekStart);
                s.setDayType(dayType);
                s.setScheduledDate(weekStart.plusDays(dayType.getDefaultDay().getValue() - 1L));
                s.setStatus(SessionStatus.PENDING);
                sessions.add(sessionRepo.save(s));
            }
        }

        // 已过期的待办自动顺延到本周最近的空闲日（周日为硬截止，无空闲日则压到周日）
        LocalDate sunday = weekStart.plusDays(6);
        for (WorkoutSession s : sessions) {
            if (s.getStatus() == SessionStatus.PENDING && s.getScheduledDate().isBefore(today)) {
                Set<LocalDate> occupied = sessions.stream()
                        .filter(o -> !o.getId().equals(s.getId()))
                        .map(WorkoutSession::getScheduledDate)
                        .collect(Collectors.toSet());
                LocalDate target = sunday;
                for (LocalDate d = today; !d.isAfter(sunday); d = d.plusDays(1)) {
                    if (!occupied.contains(d)) {
                        target = d;
                        break;
                    }
                }
                s.setScheduledDate(target);
                sessionRepo.save(s);
            }
        }
        return sessions;
    }

    @Transactional
    public void postpone(Long id, LocalDate newDate) {
        WorkoutSession session = sessionRepo.findById(id)
                .orElseThrow(() -> new BizException("训练任务不存在"));
        if (session.getStatus() != SessionStatus.PENDING) {
            throw new BizException("只有待完成的训练才能推迟");
        }
        if (newDate == null) {
            throw new BizException("请选择推迟到的日期");
        }
        LocalDate today = LocalDate.now();
        LocalDate sunday = session.getWeekStart().plusDays(6);
        if (newDate.isBefore(today)) {
            throw new BizException("不能推迟到过去的日期");
        }
        if (newDate.isAfter(sunday)) {
            throw new BizException("周日是硬截止，不能推迟到下周");
        }
        boolean occupied = sessionRepo.findByWeekStartOrderByScheduledDate(session.getWeekStart()).stream()
                .anyMatch(o -> !o.getId().equals(id) && o.getScheduledDate().equals(newDate)
                        && o.getStatus() != SessionStatus.MISSED);
        if (occupied) {
            throw new BizException("该日期已安排其他训练，请换一天");
        }
        session.setScheduledDate(newDate);
        sessionRepo.save(session);
    }

    @Transactional
    public void complete(Long id, List<SetLogVO> setLogs) {
        WorkoutSession session = sessionRepo.findById(id)
                .orElseThrow(() -> new BizException("训练任务不存在"));
        if (session.getStatus() == SessionStatus.DONE) {
            throw new BizException("该训练已完成，无需重复打卡");
        }
        session.setStatus(SessionStatus.DONE);
        session.setCompletedAt(LocalDateTime.now());
        sessionRepo.save(session);

        setLogRepo.deleteBySessionId(id);
        if (setLogs != null) {
            for (SetLogVO vo : setLogs) {
                if (vo.exerciseId() == null || vo.reps() == null) {
                    continue;
                }
                WorkoutSetLog log = new WorkoutSetLog();
                log.setSessionId(id);
                log.setExerciseId(vo.exerciseId());
                log.setSetNo(vo.setNo());
                log.setWeightKg(vo.weightKg() == null ? java.math.BigDecimal.ZERO : vo.weightKg());
                log.setReps(vo.reps());
                setLogRepo.save(log);
            }
        }
    }

    @Transactional
    public List<SessionBriefVO> weekView(LocalDate weekStart) {
        LocalDate today = LocalDate.now();
        LocalDate currentWeekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        List<WorkoutSession> sessions;
        if (weekStart.equals(currentWeekStart)) {
            sessions = settleAndPrepareWeek(today);
        } else {
            sessions = sessionRepo.findByWeekStartOrderByScheduledDate(weekStart);
            if (weekStart.isBefore(currentWeekStart)) {
                sessions.stream()
                        .filter(s -> s.getStatus() == SessionStatus.PENDING)
                        .forEach(s -> {
                            s.setStatus(SessionStatus.MISSED);
                            sessionRepo.save(s);
                        });
            }
        }
        return sessions.stream()
                .sorted(Comparator.comparing(WorkoutSession::getScheduledDate))
                .map(s -> new SessionBriefVO(s.getId(), s.getDayType().name(), s.getDayType().getLabel(),
                        s.getScheduledDate(), s.getStatus().name(), s.getCompletedAt()))
                .toList();
    }

    /** 组装带动作明细的训练 VO，含上次同类型训练的记录作为参考 */
    public SessionVO toSessionVO(WorkoutSession session) {
        List<Exercise> exercises = exerciseRepo.findByDayTypeOrderBySortOrder(session.getDayType());

        Map<Long, List<SetLogVO>> lastLogMap = sessionRepo
                .findTopByDayTypeAndStatusOrderByCompletedAtDesc(session.getDayType(), SessionStatus.DONE)
                .filter(last -> !last.getId().equals(session.getId()))
                .map(last -> groupLogs(last.getId()))
                .orElse(Map.of());
        Map<Long, List<SetLogVO>> currentLogMap = groupLogs(session.getId());

        List<ExerciseVO> exerciseVOs = exercises.stream()
                .map(e -> new ExerciseVO(e.getId(), e.getName(), e.getTargetSets(), e.getRepRange(),
                        lastLogMap.getOrDefault(e.getId(), List.of()),
                        currentLogMap.getOrDefault(e.getId(), List.of())))
                .toList();
        return new SessionVO(session.getId(), session.getDayType().name(), session.getDayType().getLabel(),
                session.getScheduledDate(), session.getStatus().name(), exerciseVOs);
    }

    private Map<Long, List<SetLogVO>> groupLogs(Long sessionId) {
        return setLogRepo.findBySessionIdOrderByExerciseIdAscSetNoAsc(sessionId).stream()
                .map(l -> new SetLogVO(l.getExerciseId(), l.getSetNo(), l.getWeightKg(), l.getReps()))
                .collect(Collectors.groupingBy(SetLogVO::exerciseId));
    }
}
