package com.hiring.hiringplatform.controller;

import com.hiring.hiringplatform.dto.LoginRequest;
import com.hiring.hiringplatform.dto.LoginResponse;
import com.hiring.hiringplatform.dto.RegisterRequest;
import com.hiring.hiringplatform.dto.UserResponse;
import com.hiring.hiringplatform.entity.User;
import com.hiring.hiringplatform.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.register(request);
        UserResponse response = new UserResponse(
                user.getId(), user.getName(), user.getEmail(), user.getRole());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return userService.login(request);
    }
}