package com.workerplatform1.controller;

import com.workerplatform1.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/users")  // This controller will handle /users related routes
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/profile")
    public String showUserProfile() {
        // Logic for showing user profile
        return "profile";  // Return the 'profile.html' form
    }

    @PostMapping("/update")
    public String updateUserDetails(@RequestParam String username,
                                    @RequestParam String email,
                                    Model model) {
        // Logic for updating user details
        model.addAttribute("success", "User details updated!");
        return "redirect:/users/profile";
    }
}
