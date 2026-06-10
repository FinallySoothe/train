package com.fitness.repository;

import com.fitness.entity.WorkoutSetLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutSetLogRepository extends JpaRepository<WorkoutSetLog, Long> {

    List<WorkoutSetLog> findBySessionIdOrderByExerciseIdAscSetNoAsc(Long sessionId);

    void deleteBySessionId(Long sessionId);
}
