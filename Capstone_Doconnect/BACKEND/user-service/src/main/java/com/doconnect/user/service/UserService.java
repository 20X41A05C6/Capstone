package com.doconnect.user.service;

import com.doconnect.user.dto.UserDTO;
import com.doconnect.user.exception.ResourceNotFoundException;
import com.doconnect.user.model.User;
import com.doconnect.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

// Service class for managing user-related operations
@Service
@RequiredArgsConstructor
public class UserService {

    // Repository for user database operations
    private final UserRepository userRepository;

    // Encoder for securing user passwords
    private final PasswordEncoder passwordEncoder;

    // Retrieves user details using the provided user ID.
    // Throws an exception if the user is not found.
    public UserDTO.UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User", id));
        return mapToResponse(user);
    }

    // Retrieves user details using the username.
    // Returns the user information as a response DTO.
    public UserDTO.UserResponse getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        return mapToResponse(user);
    }

    // Fetches all users from the database.
    // Converts each user entity into a response DTO.
    public List<UserDTO.UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    // Updates the user's profile information such as name, email, and password.
    // Saves the updated details and returns the modified user data.
    @Transactional
    public UserDTO.UserResponse updateUser(String username, UserDTO.UpdateRequest request) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getEmail() != null) user.setEmail(request.getEmail());
        if (request.getPassword() != null) user.setPassword(passwordEncoder.encode(request.getPassword()));

        return mapToResponse(userRepository.save(user));
    }

    // Changes the user's account status between active and inactive.
    // Saves the updated status in the database.
    @Transactional
    public void toggleUserStatus(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User", id));
        user.setActive(!user.isActive());
        userRepository.save(user);
    }

    // Converts a User entity into a UserResponse DTO.
    // Excludes sensitive information such as the password.
    private UserDTO.UserResponse mapToResponse(User user) {
        return UserDTO.UserResponse.builder()
            .id(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .fullName(user.getFullName())
            .role(user.getRole().name())
            .active(user.isActive())
            .createdAt(user.getCreatedAt())
            .build();
    }
}