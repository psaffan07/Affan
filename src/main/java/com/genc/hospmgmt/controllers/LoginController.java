package com.genc.hospmgmt.controllers;
 
import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
 
import com.genc.hospmgmt.entity.Appointment;
import com.genc.hospmgmt.entity.Patient;
import com.genc.hospmgmt.repository.PatientRepository;
 
@Controller
public class LoginController {
    
	@Autowired
    private PatientRepository patientRepository;
	
	@GetMapping("/landingpage")
    public String home() {
        return "landingPage";
    }
	
    // 1. Handles the request to display the login form.
    @GetMapping("/login")
    public String login() {
        return "login"; // Resolves to templates/login.html
    }
    
    // 2. PATIENT DASHBOARD: Handles the successful redirect from SecurityConfig's AuthenticationSuccessHandler.
    // Maps: /patient/dashboard  ->  templates/patient-dashboard.html
    @GetMapping("/patient/dashboard")
    public String patientDashboard(Model model, Principal principal) {
    	String email = principal.getName();
        
        // 2. Fetch the full Patient entity from DB
        Patient currentPatient = patientRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Patient not found"));

        // 3. Create a new Appointment object
        Appointment appointment = new Appointment();
        
        // 4. Pre-set the patient into the appointment
        // This ensures th:field="*{patient.name}" has data to display
        appointment.setPatient(currentPatient); 
        
        model.addAttribute("appointment", appointment);
//    	model.addAttribute("appointment", new Appointment());
        return "patient-dashboard";
    }
    
    // 3. DOCTOR DASHBOARD: Handles the successful redirect from SecurityConfig's AuthenticationSuccessHandler.
    // Maps: /doctor/dashboard  ->  templates/doctor-home.html
    @GetMapping("/doctor/dashboard")
    public String doctorDashboard() {
        // This must return the exact template name for the Doctor's view.
        return "doctor-home";
    }
    
}