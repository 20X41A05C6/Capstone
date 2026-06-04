package com.doconnect.user.controller;

import com.doconnect.user.dto.UserDTO;
import com.doconnect.user.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// REST controller for handling authentication operations
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Register, Login, Logout")
public class AuthController {

    // Service layer for authentication-related operations
    private final AuthService authService;

    // Registers a new user account in the system.
    // Returns user details along with a JWT token.
    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<UserDTO.AuthResponse> register(
            @Valid @RequestBody UserDTO.RegisterRequest request) {

        return ResponseEntity.ok(authService.register(request));
    }

    // Authenticates a user using username and password.
    // Returns user details along with a JWT token.
    @PostMapping("/login")
    @Operation(summary = "Login with username and password")
    public ResponseEntity<UserDTO.AuthResponse> login(
            @Valid @RequestBody UserDTO.LoginRequest request) {

        return ResponseEntity.ok(authService.login(request));
    }

    // Logs out the current user.
    // Client removes the JWT token since authentication is stateless.
    @PostMapping("/logout")
    @Operation(summary = "Logout (client-side token invalidation)")
    public ResponseEntity<String> logout() {

        // JWT is stateless — client just discards the token
        return ResponseEntity.ok("Logged out successfully");
    }
}