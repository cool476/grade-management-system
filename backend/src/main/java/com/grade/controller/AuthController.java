package com.grade.controller;

import com.grade.common.AuthContext;
import com.grade.common.Result;
import com.grade.dto.LoginRequest;
import com.grade.dto.LoginResponse;
import com.grade.service.AuthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 认证接口：登录、获取当前用户信息。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        return Result.success(authService.login(request.getUsername(), request.getPassword()));
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> info() {
        return Result.success(authService.profile(AuthContext.currentUserId()));
    }
}
