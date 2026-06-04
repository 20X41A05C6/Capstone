package com.doconnect.user.dto;

import com.doconnect.user.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

// DTO class containing request and response models for user operations
public class UserDTO {

    // Request DTO for user registration
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RegisterRequest {

        // Username for the new user account
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        private String username;

        // Email address of the user
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;

        // Password for the user account
        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;

        // Full name of the user
        private String fullName;
    }

    // Request DTO for user login
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LoginRequest {

        // Username used for login
        @NotBlank(message = "Username is required")
        private String username;

        // Password used for login
        @NotBlank(message = "Password is required")
        private String password;
    }

    // Response DTO returned after successful authentication
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AuthResponse {

        // JWT authentication token
        private String token;

        // Type of authentication token
        private String tokenType = "Bearer";

        // Unique identifier of the user
        private Long userId;

        // Username of the authenticated user
        private String username;

        // Email of the authenticated user
        private String email;

        // Role assigned to the user
        private String role;
    }

    // Response DTO containing user details
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserResponse {

        // Unique identifier of the user
        private Long id;

        // Username of the user
        private String username;

        // Email address of the user
        private String email;

        // Full name of the user
        private String fullName;

        // Role assigned to the user
        private String role;

        // Indicates whether the account is active
        private boolean active;

        // Timestamp when the account was created
        private LocalDateTime createdAt;
    }

    // Request DTO for updating user details
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UpdateRequest {

        // Updated full name of the user
        private String fullName;

        // Updated email address of the user
        @Email(message = "Invalid email format")
        private String email;

        // Updated password of the user
        private String password;
    }
}