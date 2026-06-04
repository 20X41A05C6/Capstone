package com.doconnect.admin.service;

import com.doconnect.admin.model.Admin;
import com.doconnect.admin.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

// Service class for loading admin details during authentication
@Service
@RequiredArgsConstructor
public class AdminUserDetailsService implements UserDetailsService {

    // Repository for fetching admin data from database
    private final AdminRepository adminRepository;

    // Loads admin details by username for Spring Security authentication
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // Retrieves admin from database or throws exception if not found
        Admin admin = adminRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("Admin not found: " + username));

        // Returns UserDetails object with ADMIN role
        return new User(
            admin.getUsername(),
            admin.getPassword(),
            List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
    }
}