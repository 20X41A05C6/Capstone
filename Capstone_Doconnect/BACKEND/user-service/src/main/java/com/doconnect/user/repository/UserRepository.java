package com.doconnect.user.repository;

import com.doconnect.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// Repository interface for performing User database operations
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Finds a user by username
    Optional<User> findByUsername(String username);

    // Finds a user by email address
    Optional<User> findByEmail(String email);

    // Checks whether a username already exists
    boolean existsByUsername(String username);

    // Checks whether an email already exists
    boolean existsByEmail(String email);
}