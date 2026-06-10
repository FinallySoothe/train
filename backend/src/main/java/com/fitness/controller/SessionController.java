package com.fitness.controller;

import com.fitness.common.ApiResponse;
import com.fitness.dto.Dtos.*;
import com.fitness.service.SessionService;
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
    public ApiResponse<Void> postpone(@PathVariable Long id, @RequestBody PostponeRequest req) {
        sessionService.postpone(id, req.newDate());
        return ApiResponse.ok(null);
    }

    @PostMapping("/{id}/complete")
    public ApiResponse<Void> complete(@PathVariable Long id, @RequestBody CompleteRequest req) {
        sessionService.complete(id, req.setLogs());
        return ApiResponse.ok(null);
    }

    @GetMapping("/week")
    public ApiResponse<List<SessionBriefVO>> week(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart) {
        LocalDate ws = weekStart == null
                ? LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                : weekStart.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return ApiResponse.ok(sessionService.weekView(ws));
    }
}
