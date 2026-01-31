package com.genc.hospmgmt.controllers;
 
import org.slf4j.Logger;
import org.slf4j.LoggerFactory; // Standard Logging Imports
import org.springframework.ui.Model;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
 
import com.genc.hospmgmt.entity.Bill;
import com.genc.hospmgmt.entity.Patient;
//import com.genc.hospmgmt.repository.BillRepository;
import com.genc.hospmgmt.repository.PatientRepository;
import com.genc.hospmgmt.service.BillingService;
//import com.genc.hospmgmt.service.PatientService;
 
import jakarta.servlet.http.HttpServletResponse;
import java.security.Principal;
import java.util.List;
 
@Controller
public class BillController {
 
    // Define the logger manually for this class
    private static final Logger logger = LoggerFactory.getLogger(BillController.class);
 
    @Autowired
    private BillingService billingService;
    
    @Autowired
    private PatientRepository patientRepository;
 
    @GetMapping("/my-bills")
    public String showMyBills(Principal principal, Model model) {
        if (principal == null) {
            logger.warn("Access attempt to /my-bills without authentication.");
            return "redirect:/login";
        }
 
        String email = principal.getName();
        logger.info("Fetching bills for patient: {}", email);
 
        try {
            Patient patient = patientRepository.findByEmail(email)
                    .orElseThrow(() -> {
                        logger.error("Database lookup failed: Patient with email {} not found.", email);
                        return new RuntimeException("Patient not found");
                    });
 
            List<Bill> bills = billingService.getBillsByPatientId(patient);
            logger.debug("Successfully retrieved {} bills for user {}.", bills.size(), email);
            
            model.addAttribute("bills", bills);
            return "my-bills";
            
        } catch (Exception e) {
            logger.error("System error while retrieving bills for {}: {}", email, e.getMessage());
            return "error";
        }
    }
 
    @GetMapping("/view-bill/{id}")
    public String viewBill(@PathVariable Integer id, Model model, Principal principal) {
        if (principal == null) {
            logger.warn("Unauthorized access attempt to view bill ID: {}", id);
            return "redirect:/login";
        }
 
        String email = principal.getName();
        logger.info("User {} requested to view detailed bill ID: {}", email, id);
 
        try {
            Patient currentPatient = patientRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Patient not found"));
 
            Bill bill = billingService.getBillById(id);
            
            // Security Check: Ensure the bill belongs to the logged-in user
            if (bill != null && bill.getPatient().getPatientId().equals(currentPatient.getPatientId())) {
                logger.info("Bill ID: {} verified and loaded for user {}.", id, email);
                model.addAttribute("bill", bill);
                model.addAttribute("patient", currentPatient);
                return "view-bill";
            }
 
            logger.error("Security Alert: User {} attempted to access Bill ID {} which does not belong to them.", email, id);
            return "redirect:/my-bills?error";
 
        } catch (Exception e) {
            logger.error("Error viewing bill {}: {}", id, e.getMessage());
            return "redirect:/my-bills?error";
        }
    }
 
    @GetMapping("/download-bill/{id}")
    public void downloadBill(@PathVariable Integer id, HttpServletResponse response) {
        // Logging the start of a potentially heavy operation (PDF generation)
        logger.info("Starting download process for Bill ID: {}", id);
        
        try {
            // Your PDF logic would go here
            // Example: pdfService.generateBill(id, response);
            
            logger.info("Bill PDF ID: {} successfully streamed to user.", id);
        } catch (Exception e) {
            logger.error("Failed to generate PDF for Bill ID: {}. Error: {}", id, e.getMessage());
        }
    }
}
 