package com.fitness.controller;

import com.fitness.common.ApiResponse;
import com.fitness.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public ApiResponse<Void> register(@RequestBody Map<String, String> body) {
        userService.register(body.get("username"), body.get("password"));
        return ApiResponse.ok(null);
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, String>> login(@RequestBody Map<String, String> body) {
        String token = userService.login(body.get("username"), body.get("password"));
        return ApiResponse.ok(Map.of("token", token));
    }
}
