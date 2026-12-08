package com.smoothiegin.controller;

import com.smoothiegin.dto.AuthResponseDto;
import com.smoothiegin.dto.LoginRequest;
import com.smoothiegin.dto.SignupRequest;
import com.smoothiegin.service.AuthService;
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

    @PostMapping("/signup")
    public AuthResponseDto signup(@RequestBody SignupRequest request) {
        return authService.signup(request);
    }

    @PostMapping("/login")
    public AuthResponseDto login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
