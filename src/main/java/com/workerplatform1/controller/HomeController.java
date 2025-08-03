package com.workerplatform1.controller;

import com.workerplatform1.service.ServiceService;
import com.workerplatform1.model.WorkerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    private final ServiceService serviceService;

    public HomeController(ServiceService serviceService) {
        this.serviceService = serviceService;
    }

    @GetMapping("/")
    public String homePage(Model model) {
        List<WorkerService> services = serviceService.getAllServices();
        model.addAttribute("services", services);
        return "home"; // Ensure home.html exists in templates
    }

    @GetMapping("/about")
    public String aboutPage() {
        return "about"; // Ensure about.html exists in templates
    }

    @GetMapping("/contact")
    public String contactPage() {
        return "contact"; // Ensure contact.html exists in templates
    }
}
