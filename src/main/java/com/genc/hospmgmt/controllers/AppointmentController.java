package com.genc.hospmgmt.controllers;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.genc.hospmgmt.entity.Appointment;
import com.genc.hospmgmt.entity.Bill;
import com.genc.hospmgmt.entity.BillStatus;
import com.genc.hospmgmt.entity.Doctor;
import com.genc.hospmgmt.entity.Patient;
import com.genc.hospmgmt.entity.Payment;
import com.genc.hospmgmt.entity.PaymentStatus;
import com.genc.hospmgmt.repository.AppointmentRepository;
import com.genc.hospmgmt.repository.DoctorRepository;
import com.genc.hospmgmt.repository.PatientRepository;
//import com.genc.hospmgmt.entity.Patient;
import com.genc.hospmgmt.service.AppointmentService;
import com.genc.hospmgmt.service.BillingService;
import com.genc.hospmgmt.service.PatientService;
import com.genc.hospmgmt.service.PaymentService;

import jakarta.servlet.http.HttpSession;
//import com.genc.hospmgmt.service.PatientService;

@Controller
public class AppointmentController {

	@Autowired
	private AppointmentService appointmentService;
//    @Autowired private PatientService patientService;

//    @Autowired
//    private PatientService patientService;

	@Autowired
	private AppointmentRepository appointmentRepository;

	@Autowired
	private PatientRepository patientRepository;
	@Autowired
	private DoctorRepository doctorRepository;
	@Autowired
	private BillingService billingService;

	@Autowired
	private PaymentService paymentService;
	
	@Autowired
	private PatientService patientService;

	/**
	 * FIX: This method runs before EVERY other mapping in this controller. It
	 * ensures the 'appointment' object is always present in the model, preventing
	 * the "Neither BindingResult nor plain target object" error.
	 */
	@ModelAttribute("appointment")
	public Appointment defaultAppointment() {
		return new Appointment();
	}

	@GetMapping("/dashboard")
	public String showDashboard() {
		// No need to manually add the attribute here anymore!
		return "patient-dashboard";
	}

	// Keep this if your login or other flows POST to dashboard
	@PostMapping("/dashboard")
	public String showDashboardPost() {
		return "patient-dashboard";
	}

//    @GetMapping("/my-appointments")
//    public String viewAppointments(Model model) {
//        List<Appointment> list = appointmentService.getAllAppointments();
//        model.addAttribute("appointments", list);
//        return "my-appointments";
//    }
	@GetMapping("/my-appointments")
	public String showMyAppointments(Model model, Principal principal) {
		// 1. Get the email of the logged-in user from the Principal
		String email = principal.getName();

		// 2. Find the Patient entity associated with that email
		Patient currentPatient = patientRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("Patient not found"));

		// 3. Fetch ONLY the appointments belonging to this patient
		List<Appointment> userAppointments = appointmentRepository.findByPatient(currentPatient);

		// 4. Add the list to the model to be displayed in the HTML
		model.addAttribute("appointments", userAppointments);

		return "my-appointments"; // This matches your HTML file name
	}

//    @GetMapping("/delete-appointment/{id}")
//    public String deleteAppointment(@PathVariable Integer id) {
//        appointmentService.deleteById(id);
//        return "redirect:/my-appointments?deleted";
//    }
	@GetMapping("/delete-appointment/{id}")
	public String deleteAppointment(@PathVariable Integer id, Principal principal) {
		Appointment appt = appointmentRepository.findById(id).orElse(null);

		// Security Check: Only delete if the appointment belongs to the logged-in user
		if (appt != null && appt.getPatient().getEmail().equals(principal.getName())) {
			appointmentRepository.delete(appt);
		}

		return "redirect:/my-appointments";
	}

	@GetMapping("/edit-appointment/{id}")
	public String showEditForm(@PathVariable Integer id, Model model) {
		Appointment appointment = appointmentService.getById(id);
		// Overwrites the empty 'appointment' from @ModelAttribute with real data
		model.addAttribute("appointment", appointment);
		return "edit-appointment";
	}

	@PostMapping("/update-appointment")
	public String updateAppointment(@ModelAttribute Appointment appointment) {
		appointmentService.saveAppointment(appointment);
		return "redirect:/my-appointments?updated";
	}

	@PostMapping("/make-appointment")
	public String processAppointment(@ModelAttribute("appointment") Appointment appointment, 
	                                 Principal principal) {
	    
	    // 1. Security Check: Ensure user is logged in
	    if (principal == null) {
	        return "redirect:/login";
	    }

	    // 2. Identify the Patient using the email from Principal
	    String email = principal.getName();
	    Patient currentPatient = patientRepository.findByEmail(email)
	            .orElseThrow(() -> new RuntimeException("Patient not found"));

	    appointment.setPatient(currentPatient);

	    // 3. Map numeric ID from dropdown to actual Category Name and Doctor
	    String selectedId = appointment.getCategory(); // e.g., "1", "2"
	    Doctor assignedDoctor = null;
	    String finalCategoryName = "";
	    double fee = 500.00;

	    if ("1".equals(selectedId)) {
	        assignedDoctor = doctorRepository.findById(1).orElse(null);
	        finalCategoryName = "General Health";
	        fee = 500.00;
	    } else if ("2".equals(selectedId)) {
	        assignedDoctor = doctorRepository.findById(2).orElse(null);
	        finalCategoryName = "Cardiology";
	        fee = 1500.00;
	    } else if ("3".equals(selectedId)) {
	        assignedDoctor = doctorRepository.findById(3).orElse(null);
	        finalCategoryName = "Dental";
	        fee = 1000.00;
	    }

	    // 4. Set final values to Appointment object
	    appointment.setCategory(finalCategoryName);
	    appointment.setDoctor(assignedDoctor);
	    appointment.setStatus(Appointment.Status.CONFIRMED);

	    // 5. Save the Appointment
	    appointmentService.saveAppointment(appointment);

	    // 6. Handle Billing
	    Bill bill = new Bill();
	    bill.setPatient(currentPatient);
	    bill.setDoctor(assignedDoctor);
	    bill.setAmount(fee);
	    bill.setBillDate(LocalDate.now());
	    bill.setStatus(BillStatus.PAID);
	    
	    Bill savedBill = billingService.generateBill(bill);

	    // 7. Record Payment
	    Payment payment = new Payment();
	    payment.setBillId(savedBill.getBillId());
	    payment.setPaymentAmount(savedBill.getAmount());
	    payment.setPaymentDate(LocalDate.now());
	    payment.setPaymentStatus(PaymentStatus.SUCCESS);
	    paymentService.makePayment(payment);

	    return "redirect:/dashboard?success";
	}
//    @PostMapping("/make-appointment")
//    public String processAppointment(@ModelAttribute("appointment") Appointment appointment, Principal principal) {
//        
//        String email = principal.getName();
//        Patient currentPatient = patientRepository.findByEmail(email)
//                .orElseThrow(() -> new RuntimeException("Patient not found"));
//
//        // Determine Doctor based on Dept
//        String dept = appointment.getTimeSlot(); 
//        Doctor assignedDoctor = null;
//        double fee = 500.00;
//
//        if ("General Health".equals(dept)) {
//            assignedDoctor = doctorRepository.findById(1).orElse(null);
//        } else if ("Cardiology".equals(dept)) {
//            assignedDoctor = doctorRepository.findById(2).orElse(null);
//            fee = 1500.00;
//        } else if ("Dental".equals(dept)) {
//            assignedDoctor = doctorRepository.findById(3).orElse(null);
//            fee = 1000.00;
//        }
//
//        
//        
//        // ... (Your existing payment and appointment saving logic)
//        
//        return "redirect:/dashboard?success";
//    }
	@GetMapping("/check-availability")
	@ResponseBody
	public boolean checkAvailability(@RequestParam String date, @RequestParam String time) {
	    try {
	        LocalDate requestedDate = LocalDate.parse(date);
	        LocalTime requestedTime = LocalTime.parse(time);

	        // Get appointments for that day
	        List<Appointment> existingAppointments = appointmentService.findByDate(requestedDate);

	        for (Appointment appt : existingAppointments) {
	            // FIX: No need to parse! Just get the value directly
	            LocalTime existingTime = appt.getTimeSlot(); 

	            if (existingTime != null) {
	                // Calculate difference in minutes
	                long minutesBetween = Math.abs(java.time.Duration.between(requestedTime, existingTime).toMinutes());

	                if (minutesBetween < 30) {
	                    return false; // Conflict found
	                }
	            }
	        }
	        return true; // No conflict
	    } catch (Exception e) {
	        e.printStackTrace(); // This prints the real error in your IDE console
	        return false; 
	    }
	}

}