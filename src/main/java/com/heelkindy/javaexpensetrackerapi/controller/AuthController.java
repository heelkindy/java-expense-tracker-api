package com.heelkindy.javaexpensetrackerapi.controller;

import com.heelkindy.javaexpensetrackerapi.model.dto.LoginRequest;
import com.heelkindy.javaexpensetrackerapi.model.dto.LoginResponse;
import com.heelkindy.javaexpensetrackerapi.model.dto.SignUpRequest;
import com.heelkindy.javaexpensetrackerapi.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public void signUp(@Valid @RequestBody SignUpRequest request) {
        authService.signUp(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
