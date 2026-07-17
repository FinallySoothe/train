package com.fitness.controller;

import com.fitness.common.ApiResponse;
import com.fitness.config.WebConfig;
import com.fitness.dto.Dtos.*;
import com.fitness.service.WeightService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/weights")
@RequiredArgsConstructor
public class WeightController {

    private final WeightService weightService;

    @GetMapping
    public ApiResponse<WeightChartVO> chart(HttpServletRequest request) {
        Long userId = WebConfig.currentUserId(request);
        if (userId == null) return ApiResponse.error("请先登录");
        return ApiResponse.ok(weightService.chart(userId));
    }

    @PostMapping
    public ApiResponse<Void> add(HttpServletRequest request, @RequestBody WeightAddRequest req) {
        Long userId = WebConfig.currentUserId(request);
        if (userId == null) return ApiResponse.error("请先登录");
        weightService.add(userId, req.date(), req.weightKg());
        return ApiResponse.ok(null);
    }
}
