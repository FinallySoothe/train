package com.fitness.repository;

import com.fitness.entity.MealLog;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MealLogRepository extends JpaRepository<MealLog, Long> {

    List<MealLog> findByUserIdAndLogDate(Long userId, LocalDate logDate);

    Optional<MealLog> findByUserIdAndLogDateAndMealType(Long userId, LocalDate logDate, Integer mealType);
}
