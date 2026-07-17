package com.fitness.service;

import com.fitness.dto.Dtos.*;
import com.fitness.entity.SessionStatus;
import com.fitness.entity.WorkoutSession;
import com.fitness.repository.MealLogRepository;
import com.fitness.repository.WeightRecordRepository;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final SessionService sessionService;
    private final MealLogRepository mealLogRepo;
    private final WeightRecordRepository weightRepo;

    @Transactional
    public DashboardVO getDashboard(Long userId, LocalDate date) {
        LocalDate today = date == null ? LocalDate.now() : date;
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate sunday = weekStart.plusDays(6);

        List<WorkoutSession> sessions = sessionService.settleAndPrepareWeek(userId, today);

        int weekDone = (int) sessions.stream().filter(s -> s.getStatus() == SessionStatus.DONE).count();
        List<WorkoutSession> pendings = sessions.stream()
                .filter(s -> s.getStatus() == SessionStatus.PENDING)
                .sorted(Comparator.comparing(WorkoutSession::getScheduledDate))
                .toList();

        WorkoutSession todaySession = sessions.stream()
                .filter(s -> s.getScheduledDate().equals(today) && s.getStatus() != SessionStatus.MISSED)
                .findFirst().orElse(null);

        AlertVO alert = buildAlert(today, sunday, sessions, pendings, todaySession);

        WorkoutSession next = pendings.stream()
                .filter(s -> s.getScheduledDate().isAfter(today))
                .findFirst().orElse(null);

        List<MealVO> meals = buildMeals(userId, today);
        BigDecimal latestWeight = weightRepo.findTopByUserIdOrderByRecordDateDesc(userId)
                .map(w -> w.getWeightKg()).orElse(null);

        List<SessionBriefVO> advanceCandidates = todaySession == null
                ? pendings.stream()
                        .filter(s -> !s.getScheduledDate().equals(today))
                        .map(s -> new SessionBriefVO(s.getId(), s.getDayType().name(), s.getDayType().getLabel(),
                                s.getScheduledDate(), s.getStatus().name(), s.getCompletedAt()))
                        .toList()
                : List.of();

        return new DashboardVO(today, weekStart, weekDone, sessions.size(), alert,
                todaySession == null ? null : sessionService.toSessionVO(userId, todaySession),
                next == null ? null : next.getScheduledDate(),
                next == null ? null : next.getDayType().getLabel(),
                meals, latestWeight, advanceCandidates);
    }

    private AlertVO buildAlert(LocalDate today, LocalDate sunday, List<WorkoutSession> sessions,
                               List<WorkoutSession> pendings, WorkoutSession todaySession) {
        if (pendings.isEmpty()) {
            boolean allDone = sessions.stream().allMatch(s -> s.getStatus() == SessionStatus.DONE);
            return allDone
                    ? new AlertVO("ALL_DONE", "本周 4 次训练已全部完成，干得漂亮！")
                    : new AlertVO("NONE", "本周训练已结束");
        }

        Set<LocalDate> doneDays = sessions.stream()
                .filter(s -> s.getStatus() == SessionStatus.DONE)
                .map(WorkoutSession::getScheduledDate)
                .filter(d -> !d.isBefore(today))
                .collect(Collectors.toSet());
        int availableDays = 0;
        for (LocalDate d = today; !d.isAfter(sunday); d = d.plusDays(1)) {
            if (!doneDays.contains(d)) {
                availableDays++;
            }
        }

        int remaining = pendings.size();
        if (availableDays < remaining) {
            return new AlertVO("IMPOSSIBLE",
                    "本周还剩 " + remaining + " 次训练，但只剩 " + availableDays + " 天可练，训练量已注定不足，能练几次是几次！");
        }
        if (availableDays == remaining) {
            String todayLabel = todaySession != null && todaySession.getStatus() == SessionStatus.PENDING
                    ? "今天的「" + todaySession.getDayType().getLabel() + "」"
                    : "今天的训练";
            return new AlertVO("LAST_CHANCE",
                    "今天是最后机会！剩余 " + remaining + " 次训练只剩 " + availableDays + " 天可练，"
                            + todayLabel + "不练，本周训练量就不够了！");
        }
        if (todaySession != null && todaySession.getStatus() == SessionStatus.PENDING) {
            return new AlertVO("INFO", "今天是「" + todaySession.getDayType().getLabel() + "」训练日，加油！");
        }
        if (todaySession != null && todaySession.getStatus() == SessionStatus.DONE) {
            return new AlertVO("NONE", "今日训练已完成，好好吃饭休息！");
        }
        return new AlertVO("REST", "今天是休息日，吃够 6 餐、睡够 8 小时");
    }

    private List<MealVO> buildMeals(Long userId, LocalDate today) {
        Map<Integer, Boolean> checkedMap = mealLogRepo.findByUserIdAndLogDate(userId, today).stream()
                .collect(Collectors.toMap(m -> m.getMealType(), m -> m.getChecked()));
        return MealPlanConfig.MEALS.stream()
                .map(def -> new MealVO(def.mealType(), def.name(), def.time(), def.content(),
                        def.calories(), checkedMap.getOrDefault(def.mealType(), false)))
                .toList();
    }
}
