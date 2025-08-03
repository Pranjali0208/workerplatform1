package com.workerplatform1.service;

import com.workerplatform1.model.Role;
import com.workerplatform1.model.User;
import com.workerplatform1.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // --- START: Added for notification integration ---
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    // --- END: Added for notification integration ---

    public boolean registerUser(String username, String email, String password, String phone, String address, String role, String firstName, String lastName) {
        logger.info("Creating user with data: username={}, email={}, role={}, phone={}, address={}, name={}",
                username, email, role, phone, address, firstName + " " + lastName);

        // Check if username already exists
        Optional<User> existingUser = userRepository.findByUsername(username);
        if (existingUser.isPresent()) {
            logger.warn("Username {} already exists!", username);
            return false;
        }

        try {
            Role userRole;
            try {
                userRole = Role.valueOf(role.toUpperCase());
            } catch (IllegalArgumentException e) {
                logger.error("Invalid role provided: {}", role, e);
                return false;
            }

            String encodedPassword = passwordEncoder.encode(password);

            User user = new User(username, email, encodedPassword, phone, address, userRole, firstName, lastName);
            userRepository.save(user);

            boolean exists = userRepository.findByUsername(username).isPresent();
            logger.info("User {} registered successfully: {}", username, exists);
            return exists;
        } catch (Exception e) {
            logger.error("Error registering user: {}", e.getMessage(), e);
            return false;
        }
    }
    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null); // Return null if user not found
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public void deleteUser(Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            logger.info("User with ID {} deleted successfully", id);
        } else {
            logger.warn("User with ID {} not found", id);
        }
    }
}