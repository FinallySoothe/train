package com.fitness.service;

import com.fitness.common.BizException;
import com.fitness.entity.MealLog;
import com.fitness.repository.MealLogRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MealService {

    private final MealLogRepository mealLogRepo;

    @Transactional
    public void check(Long userId, LocalDate date, Integer mealType, Boolean checked) {
        if (date == null || mealType == null || mealType < 1 || mealType > 6) {
            throw new BizException("参数不正确");
        }
        MealLog log = mealLogRepo.findByUserIdAndLogDateAndMealType(userId, date, mealType)
                .orElseGet(() -> {
                    MealLog m = new MealLog();
                    m.setUserId(userId);
                    m.setLogDate(date);
                    m.setMealType(mealType);
                    return m;
                });
        log.setChecked(Boolean.TRUE.equals(checked));
        mealLogRepo.save(log);
    }
}
