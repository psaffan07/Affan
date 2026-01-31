package com.genc.hospmgmt.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CustomErrorController {
    @GetMapping("/error-unauthorized")
    public String handleError(Model model) {
        model.addAttribute("status", "401");
        model.addAttribute("error", "Unauthorized");
        model.addAttribute("errorMessage", "You must login to access this page. Redirecting...");
        return "errorhandling"; // the name of your .html file
    }
}
