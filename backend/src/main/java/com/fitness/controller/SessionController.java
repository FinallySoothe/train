package com.fitness.controller;

import com.fitness.common.ApiResponse;
import com.fitness.config.WebConfig;
import com.fitness.dto.Dtos.*;
import com.fitness.service.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;

    @PostMapping("/{id}/postpone")
    public ApiResponse<Void> postpone(HttpServletRequest request,
                                        @PathVariable Long id,
                                        @RequestBody PostponeRequest req) {
        Long userId = WebConfig.currentUserId(request);
        if (userId == null) return ApiResponse.error("请先登录");
        sessionService.postpone(userId, id, req.newDate());
        return ApiResponse.ok(null);
    }

    @PostMapping("/{id}/advance")
    public ApiResponse<Void> advance(HttpServletRequest request,
                                        @PathVariable Long id,
                                        @RequestBody AdvanceRequest req) {
        Long userId = WebConfig.currentUserId(request);
        if (userId == null) return ApiResponse.error("请先登录");
        sessionService.advance(userId, id, req.targetDate());
        return ApiResponse.ok(null);
    }

    @PostMapping("/{id}/complete")
    public ApiResponse<Void> complete(HttpServletRequest request,
                                        @PathVariable Long id,
                                        @RequestBody CompleteRequest req) {
        Long userId = WebConfig.currentUserId(request);
        if (userId == null) return ApiResponse.error("请先登录");
        sessionService.complete(userId, id, req.setLogs());
        return ApiResponse.ok(null);
    }

    @GetMapping("/week")
    public ApiResponse<List<SessionBriefVO>> week(HttpServletRequest request,
                                                     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart) {
        Long userId = WebConfig.currentUserId(request);
        if (userId == null) return ApiResponse.error("请先登录");
        LocalDate ws = weekStart == null
                ? LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                : weekStart.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return ApiResponse.ok(sessionService.weekView(userId, ws));
    }
}
