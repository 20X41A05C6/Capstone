package com.doconnect.admin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.time.LocalDateTime;

// DTO class containing request and response objects for admin operations
public class AdminDTO {

    // DTO used for admin registration requests
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RegisterRequest {

        // Username entered during registration
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50)
        private String username;

        // Email entered during registration
        @NotBlank @Email
        private String email;

        // Password entered during registration
        @NotBlank @Size(min = 6)
        private String password;

        // Full name of the admin
        private String fullName;
    }

    // DTO used for admin login requests
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class LoginRequest {

        // Username for login
        @NotBlank
        private String username;

        // Password for login
        @NotBlank
        private String password;
    }

    // DTO returned after successful login or registration
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AuthResponse {

        // JWT authentication token
        private String token;

        // Token type
        private String tokenType = "Bearer";

        // Admin ID
        private Long adminId;

        // Admin username
        private String username;

        // Admin email
        private String email;

        // Admin role
        private String role = "ADMIN";
    }

    // DTO used to send admin details to clients
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AdminResponse {

        // Admin ID
        private Long id;

        // Admin username
        private String username;

        // Admin email
        private String email;

        // Admin full name
        private String fullName;

        // Admin account status
        private boolean active;

        // Account creation date and time
        private LocalDateTime createdAt;
    }
}