package com.workerplatform1.controller;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public String handleException(Exception ex, Model model) {
        System.out.println("Exception occurred: " + ex.getMessage());  // Debug log
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

}
