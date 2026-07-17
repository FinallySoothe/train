package com.fitness.controller;

import com.fitness.common.ApiResponse;
import com.fitness.config.WebConfig;
import com.fitness.dto.Dtos.DashboardVO;
import com.fitness.service.DashboardService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/dashboard")
    public ApiResponse<DashboardVO> dashboard(
            HttpServletRequest request,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        Long userId = WebConfig.currentUserId(request);
        if (userId == null) return ApiResponse.error("请先登录");
        return ApiResponse.ok(dashboardService.getDashboard(userId, date));
    }
}
