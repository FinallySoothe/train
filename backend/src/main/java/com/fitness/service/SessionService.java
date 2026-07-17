package com.fitness.service;

import com.fitness.common.BizException;
import com.fitness.dto.Dtos.*;
import com.fitness.entity.*;
import com.fitness.repository.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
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

    @Transactional
    public List<WorkoutSession> settleAndPrepareWeek(Long userId, LocalDate today) {
        LocalDate weekStart = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        List<WorkoutSession> expired = sessionRepo.findByUserIdAndStatusAndWeekStartBefore(userId, SessionStatus.PENDING, weekStart);
        expired.forEach(s -> s.setStatus(SessionStatus.MISSED));
        sessionRepo.saveAll(expired);

        List<WorkoutSession> sessions = sessionRepo.findByUserIdAndWeekStartOrderByScheduledDate(userId, weekStart);
        if (sessions.isEmpty()) {
            for (DayType dayType : DayType.values()) {
                WorkoutSession s = new WorkoutSession();
                s.setUserId(userId);
                s.setWeekStart(weekStart);
                s.setDayType(dayType);
                s.setScheduledDate(weekStart.plusDays(dayType.getDefaultDay().getValue() - 1L));
                s.setStatus(SessionStatus.PENDING);
                sessions.add(sessionRepo.save(s));
            }
        }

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
    public void postpone(Long userId, Long id, LocalDate newDate) {
        WorkoutSession session = sessionRepo.findById(id)
                .orElseThrow(() -> new BizException("训练任务不存在"));
        if (!session.getUserId().equals(userId)) {
            throw new BizException("无权操作该训练任务");
        }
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
        boolean occupied = sessionRepo.findByUserIdAndWeekStartOrderByScheduledDate(userId, session.getWeekStart()).stream()
                .anyMatch(o -> !o.getId().equals(id) && o.getScheduledDate().equals(newDate)
                        && o.getStatus() != SessionStatus.MISSED);
        if (occupied) {
            throw new BizException("该日期已安排其他训练，请换一天");
        }
        session.setScheduledDate(newDate);
        sessionRepo.save(session);
    }

    @Transactional
    public void advance(Long userId, Long id, LocalDate targetDate) {
        WorkoutSession session = sessionRepo.findById(id)
                .orElseThrow(() -> new BizException("训练任务不存在"));
        if (!session.getUserId().equals(userId)) {
            throw new BizException("无权操作该训练任务");
        }
        if (session.getStatus() != SessionStatus.PENDING) {
            throw new BizException("只有待完成的训练才能提前");
        }
        if (targetDate == null) {
            throw new BizException("请选择提前到的日期");
        }
        LocalDate today = LocalDate.now();
        LocalDate weekStart = session.getWeekStart();
        LocalDate sunday = weekStart.plusDays(6);
        if (targetDate.isBefore(today)) {
            throw new BizException("不能提前到过去的日期");
        }
        if (targetDate.isBefore(weekStart) || targetDate.isAfter(sunday)) {
            throw new BizException("只能提前到本周内的日期");
        }
        boolean occupied = sessionRepo.findByUserIdAndWeekStartOrderByScheduledDate(userId, weekStart).stream()
                .anyMatch(o -> !o.getId().equals(id) && o.getScheduledDate().equals(targetDate)
                        && o.getStatus() != SessionStatus.MISSED);
        if (occupied) {
            throw new BizException("该日期已安排其他训练，请换一天");
        }
        session.setScheduledDate(targetDate);
        sessionRepo.save(session);
    }

    @Transactional
    public void complete(Long userId, Long id, List<SetLogVO> setLogs) {
        WorkoutSession session = sessionRepo.findById(id)
                .orElseThrow(() -> new BizException("训练任务不存在"));
        if (!session.getUserId().equals(userId)) {
            throw new BizException("无权操作该训练任务");
        }
        if (session.getStatus() == SessionStatus.DONE) {
            throw new BizException("该训练已完成，无需重复打卡");
        }
        session.setStatus(SessionStatus.DONE);
        session.setCompletedAt(LocalDateTime.now());
        sessionRepo.save(session);

        setLogRepo.deleteByUserIdAndSessionId(userId, id);
        if (setLogs != null) {
            for (SetLogVO vo : setLogs) {
                if (vo.exerciseId() == null || vo.reps() == null) {
                    continue;
                }
                WorkoutSetLog log = new WorkoutSetLog();
                log.setUserId(userId);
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
    public List<SessionBriefVO> weekView(Long userId, LocalDate weekStart) {
        LocalDate today = LocalDate.now();
        LocalDate currentWeekStart = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        List<WorkoutSession> sessions;
        if (weekStart.equals(currentWeekStart)) {
            sessions = settleAndPrepareWeek(userId, today);
        } else {
            sessions = sessionRepo.findByUserIdAndWeekStartOrderByScheduledDate(userId, weekStart);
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

    public SessionVO toSessionVO(Long userId, WorkoutSession session) {
        List<Exercise> exercises = exerciseRepo.findByDayTypeOrderBySortOrder(session.getDayType());

        Map<Long, List<SetLogVO>> lastLogMap = sessionRepo
                .findTopByUserIdAndDayTypeAndStatusOrderByCompletedAtDesc(userId, session.getDayType(), SessionStatus.DONE)
                .filter(last -> !last.getId().equals(session.getId()))
                .map(last -> groupLogs(userId, last.getId()))
                .orElse(Map.of());
        Map<Long, List<SetLogVO>> currentLogMap = groupLogs(userId, session.getId());

        List<ExerciseVO> exerciseVOs = exercises.stream()
                .map(e -> new ExerciseVO(e.getId(), e.getName(), e.getTargetSets(), e.getRepRange(),
                        lastLogMap.getOrDefault(e.getId(), List.of()),
                        currentLogMap.getOrDefault(e.getId(), List.of())))
                .toList();
        return new SessionVO(session.getId(), session.getDayType().name(), session.getDayType().getLabel(),
                session.getScheduledDate(), session.getStatus().name(), exerciseVOs);
    }

    private Map<Long, List<SetLogVO>> groupLogs(Long userId, Long sessionId) {
        return setLogRepo.findByUserIdAndSessionIdOrderByExerciseIdAscSetNoAsc(userId, sessionId).stream()
                .map(l -> new SetLogVO(l.getExerciseId(), l.getSetNo(), l.getWeightKg(), l.getReps()))
                .collect(Collectors.groupingBy(SetLogVO::exerciseId));
    }
}
