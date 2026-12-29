package com.minimall.controller;

import com.minimall.dto.Result;
import com.minimall.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    // POST /api/auth/register
    @PostMapping("/register")
    public Result<?> register(@RequestBody Map<String, String> body) {
        return userService.register(
            body.get("username"),
            body.get("password"),
            body.get("nickname")
        );
    }

    // POST /api/auth/login
    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> body) {
        return userService.login(body.get("username"), body.get("password"));
    }

    // GET /api/auth/profile
    @GetMapping("/profile")
    public Result<?> profile(@RequestHeader("Authorization") String auth) {
        // 从 "Bearer xxx" 中提取 token
        String token = auth.replace("Bearer ", "");
        Long userId = jwtUtil.parseUserId(token);
        return userService.getProfile(userId);
    }

    @Autowired
    private com.minimall.util.JwtUtil jwtUtil;
}
