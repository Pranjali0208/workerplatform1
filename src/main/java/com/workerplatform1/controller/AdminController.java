package com.workerplatform1.controller;

import com.workerplatform1.model.WorkerService;
import com.workerplatform1.model.User;
import com.workerplatform1.service.ServiceService;
import com.workerplatform1.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class AdminController {

    private final ServiceService serviceService;
    private final UserService userService;

    public AdminController(ServiceService serviceService, UserService userService) {
        this.serviceService = serviceService;
        this.userService = userService;
    }

    @GetMapping("/admin-dashboard")
    public String adminDashboard(@AuthenticationPrincipal UserDetails user, Model model) {
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("username", user.getUsername());
        return "admin-dashboard";
    }

    @GetMapping("/admin/manage-services")
    public String manageServices(Model model) {
        List<WorkerService> services = serviceService.getAllServices();
        model.addAttribute("services", services);
        return "/manage_services";
    }

    @GetMapping("/admin/delete-service")
    public String deleteService(@RequestParam Long id) {
        serviceService.deleteService(id);
        return "redirect:/admin/manage-services";
    }

    @GetMapping("/admin/manage-users")
    public String manageUsers(Model model) {
        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        return "manage_users"; // Ensure this file exists in templates/admin/manage_users.html
    }

    @GetMapping("/admin/delete-user")
    public String deleteUser(@RequestParam Long id) {
        userService.deleteUser(id); // This uses the deleteUser method you defined
        return "redirect:/admin/manage-users";
    }

    // Method to view user details (optional)
    @GetMapping("/admin/view-user")
    public String viewUser(@RequestParam Long id, Model model) {
        User user = userService.getUserById(id); // Ensure this method exists in UserService
        if (user != null) {
            model.addAttribute("user", user);
            return "view_user"; // Ensure this file exists in templates/admin/view_user.html
        } else {
            model.addAttribute("error", "User not found!");
            return "redirect:/admin/manage-users";
        }
    }
}
