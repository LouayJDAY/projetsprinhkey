package com.louay.animaux.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.louay.animaux.entities.Role;
import com.louay.animaux.entities.User;
import com.louay.animaux.entities.VerificationToken;
import com.louay.animaux.repos.RoleRepository;
import com.louay.animaux.repos.UserRepository;
import com.louay.animaux.repos.VerificationTokenRepository;
import com.louay.animaux.dto.RegistrationRequest;
import com.louay.animaux.exception.EmailAlreadyExistsException;
import com.louay.animaux.exception.InvalidTokenException;
import com.louay.animaux.exception.ExpiredTokenException;
import com.louay.animaux.util.EmailSender;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;
import java.util.Calendar;

@Transactional
@Service
public class UserServiceImpl implements UserService {
    @Autowired
    UserRepository userRep;

    @Autowired
    RoleRepository roleRep;

    @Autowired
    VerificationTokenRepository verificationTokenRepo;

    @Autowired
    EmailSender emailSender;

    @Autowired
    BCryptPasswordEncoder bCryptPasswordEncoder;

    @Override
    public User saveUser(User user) {
        user.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
        return userRep.save(user);
    }

    @Override
    public User addRoleToUser(String username, String rolename) {
        User usr = userRep.findByUsername(username);
        Role r = roleRep.findByRole(rolename);
        usr.getRoles().add(r);
        return usr;
    }

    public void deleteAllUsers() {
        userRep.deleteAll();
    }

    public void deleteAllRoles() {
        roleRep.deleteAll();
    }

    @Override
    public Role addRole(Role role) {
        return roleRep.save(role);
    }

    @Override
    public User findUserByUsername(String username) {
        return userRep.findByUsername(username);
    }

    @Override
    public List<User> findAllUsers() {
        return userRep.findAll();
    }

    @Override
    public User findUserByEmail(String email) {
        return userRep.findByEmail(email);
    }

    @Override
    public User registerUser(RegistrationRequest registrationRequest) throws EmailAlreadyExistsException {
        // Vérifier si l'email existe déjà
        if (userRep.findByEmail(registrationRequest.getEmail()) != null) {
            throw new EmailAlreadyExistsException("email déjà existant!");
        }

        // Vérifier si le nom d'utilisateur existe déjà
        if (userRep.findByUsername(registrationRequest.getUsername()) != null) {
            throw new EmailAlreadyExistsException("nom d'utilisateur déjà existant!");
        }

        // Créer un nouvel utilisateur
        User newUser = new User();
        newUser.setUsername(registrationRequest.getUsername());
        newUser.setEmail(registrationRequest.getEmail());
        newUser.setPassword(bCryptPasswordEncoder.encode(registrationRequest.getPassword()));
        newUser.setEnabled(false); // Désactivé jusqu'à validation email
        userRep.save(newUser);

        // Ajouter le rôle USER par défaut
        try {
            System.out.println("=== ADDING ROLE TO USER ===");
            Role r = roleRep.findByRole("USER");
            System.out.println("Found role: " + (r != null ? r.getRole() : "NULL"));

            List<Role> roles = new ArrayList<>();
            roles.add(r);
            newUser.setRoles(roles);
            System.out.println("Set roles to user");

            userRep.save(newUser);
            System.out.println("User saved with roles");
        } catch (Exception e) {
            System.err.println("Error adding role to user: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }

        // Générer le code secret
        System.out.println("=== GENERATING VERIFICATION TOKEN ===");
        String code = this.generateCode();
        System.out.println("Generated code: " + code);

        VerificationToken token = new VerificationToken(code, newUser);
        System.out.println("Created token object");

        verificationTokenRepo.save(token);
        System.out.println("Token saved to database");

        // Envoyer par email pour valider l'email de l'utilisateur
        System.out.println("Sending email...");
        sendEmailUser(newUser, token.getToken());
        System.out.println("Email sent successfully");

        System.out.println("=== REGISTRATION COMPLETED ===");
        return newUser;
    }

    @Override
    public String generateCode() {
        Random random = new Random();
        Integer code = 100000 + random.nextInt(900000);
        return code.toString();
    }

    @Override
    public void sendEmailUser(User u, String code) {
        String emailBody = "Bonjour " + "<h1>" + u.getUsername() + "</h1>" +
                " Votre code de validation est " + "<h1>" + code + "</h1>";
        emailSender.sendEmail(u.getEmail(), emailBody);
    }

    @Override
    public User validateToken(String code) {
        System.out.println("=== VALIDATING TOKEN ===");
        System.out.println("Received code: " + code);

        VerificationToken token = verificationTokenRepo.findByToken(code);
        System.out.println("Token found: " + (token != null));

        if (token == null) {
            System.err.println("Token not found in database");
            throw new InvalidTokenException("Invalid Token");
        }

        User user = token.getUser();
        System.out.println("User found: " + user.getUsername());

        Calendar calendar = Calendar.getInstance();
        boolean isExpired = (token.getExpirationTime().getTime() - calendar.getTime().getTime()) <= 0;
        System.out.println("Token expired: " + isExpired);

        if (isExpired) {
            verificationTokenRepo.delete(token);
            System.err.println("Token expired, deleting token");
            throw new ExpiredTokenException("expired Token");
        }

        user.setEnabled(true);
        userRep.save(user);
        System.out.println("User activated successfully: " + user.getUsername());
        System.out.println("=== TOKEN VALIDATION COMPLETED ===");

        return user;
    }
}