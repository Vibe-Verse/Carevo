package com.vaibhav.config;

import com.vaibhav.Services.MyUserDetailService;
import com.vaibhav.jwt.JWTRequestValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

@Autowired
private MyUserDetailService userDetailsService;

@Autowired
private JWTRequestValidator jwtRequestValidator;

@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}

@Bean
public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
    return config.getAuthenticationManager();
}

@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowCredentials(true);
    config.addAllowedOrigin("http://localhost:3000");
    config.addAllowedHeader("*");
    config.addAllowedMethod("*");

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
}
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    // --- HTTP basics & CORS/CSRF ---
    http
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .csrf(csrf -> csrf.disable());

    // --- Authorization rules grouped by audience ---
    http.authorizeHttpRequests(auth -> auth
        // Public endpoints (no auth needed)
        .requestMatchers(
                "/api/v1/auth/**",
                "/api/v1/get/**",
                "/api/v1/get-all-cars",
                "/api/v1/get-car/**",
                "/api/v1/filter-cars",
                "/images/**"
        ).permitAll()

        // Admin-only APIs
        .requestMatchers("/api/v1/admin/**").hasAuthority("ADMIN")

        // Authenticated users (ADMIN or CUSTOMER)
        .requestMatchers("/api/v1/user/**").hasAnyAuthority("ADMIN", "CUSTOMER")

        // Everything else requires authentication
        .anyRequest().authenticated()
    );

    // --- Stateless JWT handling ---
    http.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
    http.addFilterBefore(jwtRequestValidator, UsernamePasswordAuthenticationFilter.class);

    return http.build();
}
}
