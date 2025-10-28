package com.louay.animaux.restcontrollers;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import com.louay.animaux.entities.User;
import com.louay.animaux.service.UserService;

@RestController
public class UserRestController {
    @Autowired
    UserService userService;

    @GetMapping("/users/all")
    public List<User> getAllUsers() {
        return userService.findAllUsers();
    }

    @GetMapping("/users/verifyEmail/{token}")
    public Map<String, Object> verifyEmail(@PathVariable("token") String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            System.out.println("=== EMAIL VERIFICATION CONTROLLER ===");
            System.out.println("Received token: " + token);
            
            User validatedUser = userService.validateToken(token);
            
            System.out.println("User validated successfully: " + validatedUser.getUsername());
            response.put("success", true);
            response.put("message", "Email verified successfully!");
            response.put("user", validatedUser.getUsername());
            return response;
        } catch (Exception e) {
            System.out.println("=== EMAIL VERIFICATION ERROR ===");
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Verification failed: " + e.getMessage());
            return response;
        }
    }
}