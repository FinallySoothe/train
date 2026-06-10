package com.fitness.repository;

import com.fitness.entity.DayType;
import com.fitness.entity.Exercise;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {

    List<Exercise> findByDayTypeOrderBySortOrder(DayType dayType);
}
