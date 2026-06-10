package com.fitness.controller;

import com.fitness.common.ApiResponse;
import com.fitness.dto.Dtos.DashboardVO;
import com.fitness.service.DashboardService;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    /** date 参数仅用于调试模拟"今天"，正常使用不传 */
    @GetMapping("/dashboard")
    public ApiResponse<DashboardVO> dashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.ok(dashboardService.getDashboard(date));
    }
}
