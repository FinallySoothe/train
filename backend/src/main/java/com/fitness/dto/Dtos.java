package com.fitness.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** 所有接口出入参 DTO，集中定义为 record */
public final class Dtos {

    private Dtos() {}

    /** 提醒级别: NONE 无 / REST 休息日 / INFO 今日训练 / LAST_CHANCE 最后机会 / IMPOSSIBLE 量已不足 / ALL_DONE 全部完成 */
    public record AlertVO(String level, String message) {}

    public record SetLogVO(Long exerciseId, Integer setNo, BigDecimal weightKg, Integer reps) {}

    public record ExerciseVO(Long id, String name, Integer targetSets, String repRange,
                             List<SetLogVO> lastLogs, List<SetLogVO> logs) {}

    public record SessionVO(Long id, String dayType, String dayTypeLabel, LocalDate scheduledDate,
                            String status, List<ExerciseVO> exercises) {}

    public record SessionBriefVO(Long id, String dayType, String dayTypeLabel, LocalDate scheduledDate,
                                 String status, LocalDateTime completedAt) {}

    public record MealVO(Integer mealType, String name, String time, String content,
                         Integer calories, Boolean checked) {}

    public record DashboardVO(LocalDate date, LocalDate weekStart, int weekDone, int weekTotal,
                              AlertVO alert, SessionVO todaySession,
                              LocalDate nextTrainDate, String nextTrainLabel,
                              List<MealVO> meals, BigDecimal latestWeight,
                              List<SessionBriefVO> advanceCandidates) {}

    public record PostponeRequest(LocalDate newDate) {}

    public record AdvanceRequest(LocalDate targetDate) {}

    public record CompleteRequest(List<SetLogVO> setLogs) {}

    public record MealCheckRequest(LocalDate date, Integer mealType, Boolean checked) {}

    public record WeightAddRequest(LocalDate date, BigDecimal weightKg) {}

    public record WeightPointVO(LocalDate date, BigDecimal weightKg) {}

    public record MilestoneVO(String label, BigDecimal targetKg) {}

    public record WeightChartVO(List<WeightPointVO> records, BigDecimal targetKg,
                                List<MilestoneVO> milestones) {}
}
