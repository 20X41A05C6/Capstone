package com.doconnect.user.service;

import com.doconnect.user.dto.UserDTO;
import com.doconnect.user.exception.DuplicateResourceException;
import com.doconnect.user.model.User;
import com.doconnect.user.repository.UserRepository;
import com.doconnect.user.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// Service class for handling user authentication and registration
@Service
@RequiredArgsConstructor
public class AuthService {

    // Repository for user database operations
    private final UserRepository userRepository;

    // Encoder for securing user passwords
    private final PasswordEncoder passwordEncoder;

    // Utility class for generating JWT tokens
    private final JwtUtils jwtUtils;

    // Authentication manager for validating user credentials
    private final AuthenticationManager authenticationManager;

    // Service for loading user details during authentication
    private final CustomUserDetailsService userDetailsService;

    // Registers a new user account in the system.
    // Creates the user and returns a JWT authentication token.
    public UserDTO.AuthResponse register(UserDTO.RegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException(
                "Username already taken: " + request.getUsername());
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                "Email already registered: " + request.getEmail());
        }

        User user = User.builder()
            .username(request.getUsername())
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .fullName(request.getFullName())
            .role(User.UserRole.USER)
            .active(true)
            .build();

        userRepository.save(user);

        UserDetails userDetails =
            userDetailsService.loadUserByUsername(user.getUsername());

        String token = jwtUtils.generateToken(userDetails);

        return UserDTO.AuthResponse.builder()
            .token(token)
            .userId(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .role(user.getRole().name())
            .build();
    }

    // Authenticates the user using username and password.
    // Generates and returns a JWT token after successful login.
    public UserDTO.AuthResponse login(UserDTO.LoginRequest request) {

        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getUsername(),
                request.getPassword()
            )
        );

        User user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> new RuntimeException("User not found"));

        UserDetails userDetails =
            userDetailsService.loadUserByUsername(user.getUsername());

        String token = jwtUtils.generateToken(userDetails);

        return UserDTO.AuthResponse.builder()
            .token(token)
            .userId(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .role(user.getRole().name())
            .build();
    }
}