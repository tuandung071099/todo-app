package com.example.todo_list.controller;

import com.example.todo_list.dto.request.LoginRequest;
import com.example.todo_list.dto.request.RegisterRequest;
import com.example.todo_list.dto.response.ApiResponse;
import com.example.todo_list.dto.response.AuthResponse;
import com.example.todo_list.dto.response.UserResponse;
import com.example.todo_list.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@RequestBody RegisterRequest req) {
        UserResponse data = authService.register(req);
        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(new ApiResponse<>(201, "Đăng ký thành công", data));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody LoginRequest req) {
        AuthResponse data = authService.login(req);
        return ResponseEntity.ok(new ApiResponse<>(200, "Đăng nhập thành công", data));
    }
}
