package com.vaibhav.Controllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.vaibhav.Models.User;
import com.vaibhav.Repositorys.UserRepository;
import com.vaibhav.jwt.JWTTokenGenerator;
import com.vaibhav.Services.MyUserDetailService;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JWTTokenGenerator jwtTokenGenerator;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private MyUserDetailService userDetailsService;

    // ----------------- REGISTER -----------------
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        try {
            // Validate required fields
            if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Email is required");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
            if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Password is required");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
            
            // Check if user already exists
            if (userRepository.findByEmail(user.getEmail()).isPresent()) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Email already exists");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
            }

            // Set default values for optional fields
            if (user.getFullName() == null || user.getFullName().trim().isEmpty()) {
                user.setFullName(""); // Set empty string if not provided
            }
            if (user.getAddress() == null) {
                user.setAddress("");
            }
            if (user.getPincode() == null) {
                user.setPincode("");
            }
            
            // Encode password before saving
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            
            // Make sure role is not null - default to CUSTOMER if not provided
            if (user.getRole() == null) {
                user.setRole(com.vaibhav.enums.Role.CUSTOMER); // Default role
            }
            
            // Save user
            User savedUser = userRepository.save(user);

            // Generate token after registration
            UserDetails userDetails = userDetailsService.loadUserByUsername(savedUser.getEmail());
            String token = jwtTokenGenerator.generateToken(userDetails, savedUser.getRole().name());

            // Create response - use HashMap instead of Map.of() to handle null values
            Map<String, Object> response = new HashMap<>();
            response.put("message", "User registered successfully");
            response.put("token", token);
            
            Map<String, Object> userData = new HashMap<>();
            userData.put("id", savedUser.getId());
            userData.put("fullName", savedUser.getFullName() != null ? savedUser.getFullName() : "");
            userData.put("email", savedUser.getEmail());
            userData.put("role", savedUser.getRole() != null ? savedUser.getRole().name() : "CUSTOMER");
            userData.put("address", savedUser.getAddress() != null ? savedUser.getAddress() : "");
            userData.put("pincode", savedUser.getPincode() != null ? savedUser.getPincode() : "");
            
            response.put("user", userData);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace(); // Log the full stack trace for debugging
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Registration failed: " + e.getMessage());
            errorResponse.put("details", e.getClass().getSimpleName());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    // ----------------- LOGIN -----------------
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginRequest) {
        try {
            String email = loginRequest.get("email");
            String password = loginRequest.get("password");
            
            if (email == null || password == null) {
                return ResponseEntity.badRequest().body("Email and password are required");
            }

            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
            );

            // Set authentication in context
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Get user from repository
            User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

            // Generate token
            UserDetails userDetails = userDetailsService.loadUserByUsername(email);
            String token = jwtTokenGenerator.generateToken(userDetails, user.getRole().name());

            // Create response - use HashMap instead of Map.of() to handle null values
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Login successful");
            response.put("token", token);
            
            Map<String, Object> userData = new HashMap<>();
            userData.put("id", user.getId());
            userData.put("fullName", user.getFullName() != null ? user.getFullName() : "");
            userData.put("email", user.getEmail());
            userData.put("role", user.getRole() != null ? user.getRole().name() : "CUSTOMER");
            userData.put("address", user.getAddress() != null ? user.getAddress() : "");
            userData.put("pincode", user.getPincode() != null ? user.getPincode() : "");
            
            response.put("user", userData);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Invalid credentials: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
    }
}