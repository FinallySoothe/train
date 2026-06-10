package com.fitness.controller;

import com.fitness.common.ApiResponse;
import com.fitness.dto.Dtos.MealCheckRequest;
import com.fitness.service.MealService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/meals")
@RequiredArgsConstructor
public class MealController {

    private final MealService mealService;

    @PutMapping("/check")
    public ApiResponse<Void> check(@RequestBody MealCheckRequest req) {
        mealService.check(req.date(), req.mealType(), req.checked());
        return ApiResponse.ok(null);
    }
}
