package com.doconnect.admin.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

// Entity class representing an admin account in the system
@Entity
@Table(name = "admins")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Admin {

    // Primary key with auto-increment value
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Unique username for admin login
    @Column(unique = true, nullable = false)
    private String username;

    // Unique email address of the admin
    @Column(unique = true, nullable = false)
    private String email;

    // Stores the encrypted admin password
    @Column(nullable = false)
    private String password;

    // Stores the full name of the admin
    @Column(name = "full_name")
    private String fullName;

    // Indicates whether the admin account is active
    @Column(name = "is_active")
    private boolean active = true;

    // Stores the account creation timestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}