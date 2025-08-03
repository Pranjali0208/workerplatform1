package com.workerplatform1.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String loginPage(@AuthenticationPrincipal UserDetails user) {
        if (user != null) {
            System.out.println("🟢 User is already logged in, redirecting to dashboard...");
            return "redirect:/dashboard";  // 🚀 Prevent logged-in users from accessing login
        }
        System.out.println("🟢 Displaying Login Page");
        return "login";
    }
}
