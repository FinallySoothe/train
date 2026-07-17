package com.fitness.repository;

import com.fitness.entity.DayType;
import com.fitness.entity.SessionStatus;
import com.fitness.entity.WorkoutSession;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession, Long> {

    List<WorkoutSession> findByUserIdAndWeekStartOrderByScheduledDate(Long userId, LocalDate weekStart);

    List<WorkoutSession> findByUserIdAndStatusAndWeekStartBefore(Long userId, SessionStatus status, LocalDate weekStart);

    Optional<WorkoutSession> findTopByUserIdAndDayTypeAndStatusOrderByCompletedAtDesc(Long userId, DayType dayType, SessionStatus status);

    long countByUserIdAndWeekStart(Long userId, LocalDate weekStart);
}
