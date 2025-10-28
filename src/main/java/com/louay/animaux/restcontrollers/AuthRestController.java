package com.louay.animaux.restcontrollers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.louay.animaux.dto.LoginRequest;
import com.louay.animaux.entities.User;
import com.louay.animaux.security.JWTAuthenticationFilter;
import com.louay.animaux.service.UserService;

@RestController
@RequestMapping("/users")
public class AuthRestController {

    @Autowired
    private AuthenticationConfiguration authenticationConfiguration;
    
    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest loginRequest) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            System.out.println("=== LOGIN CONTROLLER ===");
            System.out.println("Login attempt for: " + loginRequest.getUsername());
            
            // Authenticate user
            AuthenticationManager authManager = authenticationConfiguration.getAuthenticationManager();
            Authentication authentication = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(), 
                    loginRequest.getPassword()
                )
            );
            
            // Get user details
            User user = userService.findUserByUsername(loginRequest.getUsername());
            
            if (!user.getEnabled()) {
                System.out.println("User account not verified: " + loginRequest.getUsername());
                response.put("success", false);
                response.put("message", "Account not verified. Please check your email for verification code.");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Extract roles for JWT token
            List<String> roles = new ArrayList<>();
            user.getRoles().forEach(role -> {
                roles.add("ROLE_" + role.getRole());  // Spring Security expects ROLE_ prefix
            });
            
            // Generate JWT token with roles
            String token = JWTAuthenticationFilter.generateToken(loginRequest.getUsername(), roles);
            
            System.out.println("Login successful for: " + loginRequest.getUsername());
            response.put("success", true);
            response.put("message", "Login successful");
            response.put("token", token);
            response.put("username", user.getUsername());
            response.put("roles", user.getRoles());
            
            return ResponseEntity.ok(response);
            
        } catch (AuthenticationException e) {
            System.out.println("=== LOGIN ERROR ===");
            System.out.println("Authentication failed for: " + loginRequest.getUsername());
            System.out.println("Error: " + e.getMessage());
            
            response.put("success", false);
            response.put("message", "Invalid username or password");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            System.out.println("=== UNEXPECTED LOGIN ERROR ===");
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
            
            response.put("success", false);
            response.put("message", "Login failed: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}