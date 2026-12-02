package com.example.iamservice.auth.controller;

import com.example.iamservice.auth.service.LoginSessions;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class VehiclePermissionController {
    private final LoginSessions loginSessions;

    public VehiclePermissionController(LoginSessions loginSessions) {
        this.loginSessions = loginSessions;
    }

    @GetMapping("/internal/auth/vehicle-deletion")
    public ResponseEntity<Void> checkDeletion(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        if (!loginSessions.mayDeleteVehicle(authorization)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.noContent().build();
    }
}
