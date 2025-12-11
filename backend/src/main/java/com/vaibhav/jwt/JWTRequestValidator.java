package com.vaibhav.jwt;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.vaibhav.Services.MyUserDetailService;

import io.jsonwebtoken.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JWTRequestValidator extends OncePerRequestFilter {

    @Autowired
    private JWTTokenGenerator jwtTokenGenerator;

    @Autowired
    private MyUserDetailService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException, java.io.IOException {

        String path = request.getServletPath();

        // Skip validation for public endpoints
        if (isPublicPath(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extract the Authorization header
        final String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        String username = null;
        try {
            username = jwtTokenGenerator.extractUsername(token);
        } catch (Exception e) {
            logger.error("Invalid JWT: " + e.getMessage());
            filterChain.doFilter(request, response);
            return;
        }

        // If user already authenticated → skip
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (jwtTokenGenerator.validateToken(token, userDetails)) {

                // Extract role from token
                String role = jwtTokenGenerator.extractRole(token);
                
                // Default to CUSTOMER if role is null or empty
                if (role == null || role.isEmpty()) {
                    role = "CUSTOMER";
                }

                // Create authority from JWT
                SimpleGrantedAuthority authority =
                        new SimpleGrantedAuthority(role);  // "ADMIN" or "CUSTOMER"

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                Collections.singleton(authority)
                        );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }


    // Defines which routes are public
    private boolean isPublicPath(String path) {
        return path.startsWith("/api/v1/auth") ||
               path.startsWith("/api/v1/get") ||
               path.equals("/api/v1/get-all-cars") ||
               path.startsWith("/api/v1/get-car/") ||
               path.startsWith("/api/v1/filter-cars") ||
               path.startsWith("/images");
    }
}
