package com.heelkindy.javaexpensetrackerapi.service;

import com.heelkindy.javaexpensetrackerapi.model.dto.LoginRequest;
import com.heelkindy.javaexpensetrackerapi.model.dto.LoginResponse;
import com.heelkindy.javaexpensetrackerapi.model.dto.SignUpRequest;
import com.heelkindy.javaexpensetrackerapi.model.entity.User;
import com.heelkindy.javaexpensetrackerapi.repository.UserRepository;
import com.heelkindy.javaexpensetrackerapi.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public void signUp(SignUpRequest request) {
        if (userRepository.existsUserByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username đã tồn tại: " + request.getUsername());
        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());
        User user = new User(request.getUsername(), hashedPassword);

        userRepository.save(user);
    }

    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        String token = jwtService.generateToken(request.getUsername());
        return new LoginResponse(token);
    }
}
