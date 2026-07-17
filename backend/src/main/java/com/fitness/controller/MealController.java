package com.fitness.controller;

import com.fitness.common.ApiResponse;
import com.fitness.config.WebConfig;
import com.fitness.dto.Dtos.MealCheckRequest;
import com.fitness.service.MealService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/meals")
@RequiredArgsConstructor
public class MealController {

    private final MealService mealService;

    @PutMapping("/check")
    public ApiResponse<Void> check(HttpServletRequest request, @RequestBody MealCheckRequest req) {
        Long userId = WebConfig.currentUserId(request);
        if (userId == null) return ApiResponse.error("请先登录");
        mealService.check(userId, req.date(), req.mealType(), req.checked());
        return ApiResponse.ok(null);
    }
}
