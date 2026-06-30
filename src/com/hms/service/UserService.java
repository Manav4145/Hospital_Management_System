package com.hms.service;

import java.util.List;
import com.hms.dao.UserDAO;
import com.hms.model.User;
import com.hms.model.Role;
import com.hms.util.PasswordHasher;
import com.hms.util.InputValidator;
import com.hms.util.CustomExceptions.ValidationException;
import com.hms.util.CustomExceptions.AuthenticationException;

public class UserService {
    private final UserDAO userDAO = new UserDAO();

    public User login(String username, String password) {
        if (!InputValidator.isNonEmpty(username) || !InputValidator.isNonEmpty(password)) {
            throw new ValidationException("Username and password cannot be empty.");
        }
        String passwordHash = PasswordHasher.hash(password);
        User user = userDAO.authenticate(username, passwordHash);
        if (user == null) {
            throw new AuthenticationException("Invalid username or password.");
        }
        return user;
    }

    public int register(String username, String password, String email, Role role) {
        if (!InputValidator.isValidUsername(username)) {
            throw new ValidationException("Username must be at least 4 characters long.");
        }
        if (!InputValidator.isValidPassword(password)) {
            throw new ValidationException("Password must be at least 6 characters and contain both letters and digits.");
        }
        if (!InputValidator.isValidEmail(email)) {
            throw new ValidationException("Invalid email format.");
        }
        if (role == null) {
            throw new ValidationException("Role must be specified.");
        }

        if (userDAO.getByUsername(username) != null) {
            throw new ValidationException("Username is already taken.");
        }

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(PasswordHasher.hash(password));
        user.setEmail(email);
        user.setRole(role);

        return userDAO.create(user);
    }

    public boolean updatePassword(int userId, String newPassword) {
        if (!InputValidator.isValidPassword(newPassword)) {
            throw new ValidationException("Password must be at least 6 characters and contain both letters and digits.");
        }
        String passwordHash = PasswordHasher.hash(newPassword);
        return userDAO.updatePassword(userId, passwordHash);
    }

    public List<User> getAllUsers() {
        return userDAO.getAll();
    }

    public boolean deleteUser(int userId) {
        return userDAO.delete(userId);
    }

    public boolean hasAdmin() {
        return userDAO.getUserCount() > 0;
    }
}
