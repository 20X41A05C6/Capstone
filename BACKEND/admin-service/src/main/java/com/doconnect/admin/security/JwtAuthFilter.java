package com.doconnect.admin.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// Filter that validates JWT token for every incoming request
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    // Utility class for JWT operations
    private final JwtUtils jwtUtils;

    // Service for loading user details from database
    private final UserDetailsService userDetailsService;

    // Executes once for every HTTP request
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain)
            throws ServletException, IOException {

        // Retrieves Authorization header from request
        String header = request.getHeader("Authorization");

        // Skips filter if token is missing or invalid format
        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        try {
            // Extracts token by removing "Bearer "
            String token = header.substring(7);

            // Extracts username from token
            String username = jwtUtils.extractUsername(token);

            // Authenticates user if not already authenticated
            if (username != null &&
                SecurityContextHolder.getContext().getAuthentication() == null) {

                // Loads user details from database
                UserDetails ud = userDetailsService.loadUserByUsername(username);

                // Validates token against user details
                if (jwtUtils.isTokenValid(token, ud)) {

                    // Creates authentication object
                    var auth = new UsernamePasswordAuthenticationToken(
                            ud,
                            null,
                            ud.getAuthorities()
                    );

                    // Adds request details to authentication object
                    auth.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    // Stores authentication in security context
                    SecurityContextHolder.getContext()
                            .setAuthentication(auth);
                }
            }

        // Ignores exceptions during token processing
        } catch (Exception ignored) {}

        // Continues filter chain execution
        chain.doFilter(request, response);
    }
}