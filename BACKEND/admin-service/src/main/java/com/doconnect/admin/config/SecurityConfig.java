package com.doconnect.admin.config;

import com.doconnect.admin.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

// Security configuration class for authentication and authorization
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    // JWT filter for token validation
    private final JwtAuthFilter jwtAuthFilter;

    // Service for loading user details
    private final UserDetailsService userDetailsService;

    // Configures Spring Security filter chain
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Enables CORS configuration
            .cors(c -> c.configurationSource(corsSource()))

            // Disables CSRF protection
            .csrf(c -> c.disable())

            // Configures API authorization rules
            .authorizeHttpRequests(a -> a
                .requestMatchers(
                    "/api/admin/auth/**",
                    "/h2-console/**",
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/api-docs/**"
                ).permitAll()
                .anyRequest().authenticated()
            )

            // Makes application stateless for JWT authentication
            .sessionManagement(s ->
                s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // Sets custom authentication provider
            .authenticationProvider(authProvider())

            // Adds JWT filter before username/password filter
            .addFilterBefore(
                jwtAuthFilter,
                UsernamePasswordAuthenticationFilter.class
            )

            // Allows H2 console frames
            .headers(h -> h.frameOptions(f -> f.disable()));

        return http.build();
    }

    // Configures CORS settings
    @Bean
    public CorsConfigurationSource corsSource() {
        CorsConfiguration cfg = new CorsConfiguration();

        // Allows requests from any origin
        cfg.setAllowedOriginPatterns(List.of("*"));

        // Allows specified HTTP methods
        cfg.setAllowedMethods(
            Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
        );

        // Allows specified headers
        cfg.setAllowedHeaders(
            Arrays.asList("Authorization", "Content-Type")
        );

        // Allows credentials such as cookies and authorization headers
        cfg.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource src =
                new UrlBasedCorsConfigurationSource();

        src.registerCorsConfiguration("/**", cfg);

        return src;
    }

    // Configures authentication provider
    @Bean
    public AuthenticationProvider authProvider() {
        DaoAuthenticationProvider p = new DaoAuthenticationProvider();

        // Sets custom UserDetailsService
        p.setUserDetailsService(userDetailsService);

        // Sets password encoder
        p.setPasswordEncoder(passwordEncoder());

        return p;
    }

    // Provides AuthenticationManager bean
    @Bean
    public AuthenticationManager authManager(
            AuthenticationConfiguration cfg
    ) throws Exception {
        return cfg.getAuthenticationManager();
    }

    // Provides BCrypt password encoder bean
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}