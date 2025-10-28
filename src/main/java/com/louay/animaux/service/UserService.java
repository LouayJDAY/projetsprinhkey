package com.louay.animaux.service;

import com.louay.animaux.entities.Role;
import com.louay.animaux.entities.User;
import com.louay.animaux.dto.RegistrationRequest;
import com.louay.animaux.exception.EmailAlreadyExistsException;
import java.util.List;

public interface UserService {
    User saveUser(User user);

    User findUserByUsername(String username);

    User findUserByEmail(String email);

    Role addRole(Role role);

    User addRoleToUser(String username, String rolename);

    List<User> findAllUsers();

    User registerUser(RegistrationRequest registrationRequest) throws EmailAlreadyExistsException;

    User validateToken(String code);

    void sendEmailUser(User user, String code);

    String generateCode();
}