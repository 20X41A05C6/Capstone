package com.doconnect.admin.controller;

import com.doconnect.admin.dto.AdminDTO;
import com.doconnect.admin.service.AdminAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// REST controller for admin authentication APIs
@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
@Tag(name = "Admin Authentication")
public class AdminAuthController {

    // Service for admin registration and login operations
    private final AdminAuthService authService;

    // API to register a new admin
    @PostMapping("/register")
    @Operation(summary = "Register new admin")
    public ResponseEntity<AdminDTO.AuthResponse> register(@Valid @RequestBody AdminDTO.RegisterRequest req) {
        return ResponseEntity.ok(authService.register(req));
    }

    // API for admin login
    @PostMapping("/login")
    @Operation(summary = "Admin login")
    public ResponseEntity<AdminDTO.AuthResponse> login(@Valid @RequestBody AdminDTO.LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    // API for admin logout
    @PostMapping("/logout")
    @Operation(summary = "Admin logout (client-side)")
    public ResponseEntity<String> logout() {
        return ResponseEntity.ok("Admin logged out successfully");
    }
}