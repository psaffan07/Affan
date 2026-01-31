package com.genc.hospmgmt.controllers;

//import java.security.Principal;
//import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;

import com.genc.hospmgmt.entity.Bill;
//import com.genc.hospmgmt.entity.Patient;
//import com.genc.hospmgmt.repository.BillRepository;
//import com.genc.hospmgmt.repository.PatientRepository;
import com.genc.hospmgmt.service.BillingService;
//import com.genc.hospmgmt.service.PatientService;

@Controller
@RequestMapping("/api/billing")
public class BillingController {
    @Autowired private BillingService billingService;
//    @Autowired private BillRepository billingRepository;

    @PostMapping("/generate")
    public Bill generateBill(@RequestBody Bill bill) { 
        return billingService.generateBill(bill); // [cite: 83]
    }

    @GetMapping("/{id}")
    public Bill getBillDetails(@PathVariable Integer id) { 
        return billingService.getBillDetails(id); // [cite: 84]
    }
//    @Autowired private PatientRepository patientRepository; // To get logged-in patient ID

//    @GetMapping("/my-bills")
//    public String viewMyBills(Model model, Principal principal) {
//        // 1. Get logged-in patient details using principal.getName() (email)
//        Patient patient = patientService.findByEmail(principal.getName());
//        
//        // 2. Fetch bills for this patient
//        List<Bill> bills = billingService.getPatientBills(patient.getPatientId());
//        
//        model.addAttribute("bills", bills);
//        return "my-bills"; // This would be your new HTML page
//    }
//    
    
}