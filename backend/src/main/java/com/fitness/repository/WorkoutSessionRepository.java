package com.fitness.repository;

import com.fitness.entity.DayType;
import com.fitness.entity.SessionStatus;
import com.fitness.entity.WorkoutSession;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession, Long> {

    List<WorkoutSession> findByWeekStartOrderByScheduledDate(LocalDate weekStart);

    List<WorkoutSession> findByStatusAndWeekStartBefore(SessionStatus status, LocalDate weekStart);

    Optional<WorkoutSession> findTopByDayTypeAndStatusOrderByCompletedAtDesc(DayType dayType, SessionStatus status);
}
