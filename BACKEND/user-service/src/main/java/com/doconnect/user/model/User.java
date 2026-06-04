package com.doconnect.user.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

// Entity class representing a user in the DoConnect application
@Entity // Maps this class to a database table
@Table(name = "users") // Specifies the table name as 'users'
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    // Primary key of the user table
    @Id // Marks this field as the primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-generates ID values
    private Long id;

    // Unique username used for login and identification
    @NotBlank
    @Size(min = 3, max = 50)
    @Column(unique = true, nullable = false)
    private String username;

    // User email address
    @NotBlank
    @Email
    @Column(unique = true, nullable = false)
    private String email;

    // Encrypted user password
    @NotBlank
    @Column(nullable = false)
    private String password;

    // Full name of the user
    @Column(name = "full_name")
    private String fullName;

    // Role assigned to the user (USER or ADMIN)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role = UserRole.USER;

    // Indicates whether the user account is active
    @Column(name = "is_active")
    private boolean active = true;

    // Stores the account creation timestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Stores the last update timestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // List of questions posted by the user
    @JsonIgnore
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Question> questions;

    // List of answers posted by the user
    @JsonIgnore
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Answer> answers;

    // Sets creation and update timestamps before saving a new user
    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        if (this.createdAt == null) this.createdAt = now;
        if (this.updatedAt == null) this.updatedAt = now;
    }

    // Updates the modified timestamp before updating the user record
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Defines available roles in the application
    public enum UserRole {
        USER, ADMIN
    }
}