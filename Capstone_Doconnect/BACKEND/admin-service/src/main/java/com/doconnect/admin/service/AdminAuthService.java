package com.doconnect.admin.service;

import com.doconnect.admin.dto.AdminDTO;
import com.doconnect.admin.exception.DuplicateResourceException;
import com.doconnect.admin.model.Admin;
import com.doconnect.admin.repository.AdminRepository;
import com.doconnect.admin.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// Service class for admin registration and login operations
@Service
@RequiredArgsConstructor
public class AdminAuthService {

    // Repository for admin database operations
    private final AdminRepository adminRepository;

    // Encoder for encrypting passwords
    private final PasswordEncoder passwordEncoder;

    // Utility class for JWT token generation
    private final JwtUtils jwtUtils;

    // Handles authentication process
    private final AuthenticationManager authManager;

    // Loads admin user details for Spring Security
    private final AdminUserDetailsService userDetailsService;

    // Registers a new admin account
    public AdminDTO.AuthResponse register(AdminDTO.RegisterRequest req) {

        // Checks if username already exists
        if (adminRepository.existsByUsername(req.getUsername()))
            throw new DuplicateResourceException("Username taken: " + req.getUsername());

        // Checks if email already exists
        if (adminRepository.existsByEmail(req.getEmail()))
            throw new DuplicateResourceException("Email already used: " + req.getEmail());

        // Creates a new admin entity
        Admin admin = Admin.builder()
            .username(req.getUsername())
            .email(req.getEmail())
            .password(passwordEncoder.encode(req.getPassword()))
            .fullName(req.getFullName())
            .active(true)
            .build();

        // Saves admin to database
        adminRepository.save(admin);

        // Loads admin details for token generation
        UserDetails ud = userDetailsService.loadUserByUsername(admin.getUsername());

        // Returns authentication response with JWT token
        return AdminDTO.AuthResponse.builder()
            .token(jwtUtils.generateToken(ud))
            .adminId(admin.getId())
            .username(admin.getUsername())
            .email(admin.getEmail())
            .build();
    }

    // Authenticates admin and generates JWT token
    public AdminDTO.AuthResponse login(AdminDTO.LoginRequest req) {

        // Validates username and password
        authManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                req.getUsername(),
                req.getPassword()
            )
        );

        // Fetches admin details from database
        Admin admin = adminRepository.findByUsername(req.getUsername())
            .orElseThrow(() -> new RuntimeException("Admin not found"));

        // Loads admin details for token generation
        UserDetails ud = userDetailsService.loadUserByUsername(admin.getUsername());

        // Returns authentication response with JWT token
        return AdminDTO.AuthResponse.builder()
            .token(jwtUtils.generateToken(ud))
            .adminId(admin.getId())
            .username(admin.getUsername())
            .email(admin.getEmail())
            .build();
    }
}