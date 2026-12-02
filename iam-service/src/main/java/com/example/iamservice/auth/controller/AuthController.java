package com.example.iamservice.auth.controller;

import com.example.iamservice.auth.dto.LoginRequest;
import com.example.iamservice.auth.dto.RegisterRequest;
import com.example.iamservice.auth.service.AuthService;
import com.example.iamservice.auth.service.LoginSessions;
import com.example.iamservice.user.model.User;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final LoginSessions loginSessions;

    public AuthController(AuthService authService, LoginSessions loginSessions) {
        this.authService = authService;
        this.loginSessions = loginSessions;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(
            @Valid @RequestBody RegisterRequest request
    ) {

        User user = authService.register(request);

        return ResponseEntity.ok(
                Map.of(
                        "id", user.getId(),
                        "name", user.getName(),
                        "email", user.getEmail(),
                        "role", user.getRole()
                )
        );
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @Valid @RequestBody LoginRequest request
    ) {

        User user = authService.login(request);

        return ResponseEntity.ok(
                Map.of(
                        "id", user.getId(),
                        "name", user.getName(),
                        "email", user.getEmail(),
                        "role", user.getRole(),
                        "accessToken", loginSessions.issue(user.getId()),
                        "message", "Login correcto"
                )
        );
    }
}
