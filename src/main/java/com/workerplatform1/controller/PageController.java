package com.workerplatform1.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/about-us")
    public String aboutUs() {
        return "about-us"; // This maps to src/main/resources/templates/about-us.html
    }
    @GetMapping("/contact-us")
    public String contactUs() {
        return "contact-us"; // Loads contact-us.html from templates
    }
}
