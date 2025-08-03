package com.workerplatform1.controller;

import com.workerplatform1.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")  // Changed the base path to /auth
public class RegistrationController {

    @Autowired
    private UserService userService;

    @GetMapping("/register")
    public String showRegistrationForm() {
        return "register";  // Returns the 'register.html' form
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String username,
                               @RequestParam String email,
                               @RequestParam String password,
                               @RequestParam String phone,
                               @RequestParam String address,
                               @RequestParam String role,
                               @RequestParam String firstName,
                               @RequestParam String lastName,
                               Model model) {

        boolean isRegistered = userService.registerUser(username, email, password, phone, address, role, firstName, lastName);

        if (isRegistered) {
            model.addAttribute("success", "User registered successfully!");
            return "redirect:/login";  // Redirect to the login page after successful registration
        } else {
            model.addAttribute("error", "Registration failed! Username already exists or invalid data.");
            return "register";  // Return to the registration page with an error message
        }
    }
}
