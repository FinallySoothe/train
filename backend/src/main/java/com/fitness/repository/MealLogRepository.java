package com.fitness.repository;

import com.fitness.entity.MealLog;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MealLogRepository extends JpaRepository<MealLog, Long> {

    List<MealLog> findByLogDate(LocalDate logDate);

    Optional<MealLog> findByLogDateAndMealType(LocalDate logDate, Integer mealType);
}
