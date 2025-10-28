package com.louay.animaux.restcontrollers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestMethod;
import com.louay.animaux.dto.RegistrationRequest;
import com.louay.animaux.entities.User;
import com.louay.animaux.exception.EmailAlreadyExistsException;
import com.louay.animaux.service.UserService;

@RestController
@RequestMapping("/users/api")
public class RegistrationRestController {

    @Autowired
    private UserService userService;

    @GetMapping("/test")
    public ResponseEntity<String> testCors() {
        return ResponseEntity.ok("CORS test successful");
    }

    @RequestMapping(value = "/register", method = RequestMethod.OPTIONS)
    public ResponseEntity<?> handlePreflight() {
        return ResponseEntity.ok().build();
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegistrationRequest registrationRequest) {
        try {
            System.out.println("=== REGISTRATION CONTROLLER ===");
            System.out.println("Received registration request for: " + registrationRequest.getUsername());
            System.out.println("Email: " + registrationRequest.getEmail());

            User newUser = userService.registerUser(registrationRequest);

            // Retourner une réponse de succès sans informations sensibles
            return ResponseEntity.ok().body(new RegistrationResponse(
                    "Utilisateur créé avec succès",
                    newUser.getUsername(),
                    newUser.getEmail()));
        } catch (EmailAlreadyExistsException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            System.out.println("=== REGISTRATION ERROR ===");
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse("Erreur lors de la création de l'utilisateur: " + e.getMessage()));
        }
    }

    // Classe interne pour la réponse de succès
    public static class RegistrationResponse {
        private String message;
        private String username;
        private String email;

        public RegistrationResponse(String message, String username, String email) {
            this.message = message;
            this.username = username;
            this.email = email;
        }

        // Getters
        public String getMessage() {
            return message;
        }

        public String getUsername() {
            return username;
        }

        public String getEmail() {
            return email;
        }
    }

    // Classe interne pour la réponse d'erreur
    public static class ErrorResponse {
        private String error;

        public ErrorResponse(String error) {
            this.error = error;
        }

        public String getError() {
            return error;
        }
    }
}