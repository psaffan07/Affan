package com.genc.hospmgmt.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.genc.hospmgmt.entity.Patient;
import com.genc.hospmgmt.service.PatientService;
import org.springframework.security.crypto.password.PasswordEncoder;

@Controller
public class SignUpController {
	@Autowired
	PatientService pt;
//	@Autowired
//    private PasswordEncoder passwordEncoder;
    @GetMapping("/signup")
    public String showSignUpForm(org.springframework.ui.Model model) {
        // This 'patientForm' name must match the th:object in your HTML
        model.addAttribute("patientForm", new com.genc.hospmgmt.entity.Patient()); 
        return "signup"; 
    }
    @PostMapping("/signup")
    public String registerPatient(@ModelAttribute("patientForm") Patient patient) {
        // 1. Save the patient using your service
        pt.addService(patient); 
        
        // 2. Redirect to login page
        return "redirect:/login"; 
    }
}