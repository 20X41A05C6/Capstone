package com.doconnect.admin.repository;

import com.doconnect.admin.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// Repository interface for performing database operations on Admin entity
@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {

    // Finds an admin by username
    Optional<Admin> findByUsername(String username);

    // Checks whether a username already exists
    boolean existsByUsername(String username);

    // Checks whether an email already exists
    boolean existsByEmail(String email);
}