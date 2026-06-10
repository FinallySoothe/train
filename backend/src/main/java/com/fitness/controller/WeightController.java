package com.fitness.controller;

import com.fitness.common.ApiResponse;
import com.fitness.dto.Dtos.*;
import com.fitness.service.WeightService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/weights")
@RequiredArgsConstructor
public class WeightController {

    private final WeightService weightService;

    @GetMapping
    public ApiResponse<WeightChartVO> chart() {
        return ApiResponse.ok(weightService.chart());
    }

    @PostMapping
    public ApiResponse<Void> add(@RequestBody WeightAddRequest req) {
        weightService.add(req.date(), req.weightKg());
        return ApiResponse.ok(null);
    }
}
