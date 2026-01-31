package com.genc.hospmgmt.controllers;

import java.util.List;

import org.springframework.data.domain.Page; // 🚨 NEW IMPORT
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest; // 🚨 NEW IMPORT
import org.springframework.data.domain.Pageable; // 🚨 NEW IMPORT
import org.springframework.data.domain.Sort; // 🚨 NEW IMPORT: Need Sort
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.genc.hospmgmt.entity.Appointment;
import com.genc.hospmgmt.entity.Doctor;
import com.genc.hospmgmt.entity.MedicalRecord;
import com.genc.hospmgmt.entity.Patient;
import com.genc.hospmgmt.service.AppointmentService;
import com.genc.hospmgmt.service.DoctorService;
import com.genc.hospmgmt.service.MedicalRecordService;
import com.genc.hospmgmt.repository.AppointmentRepository;
import com.genc.hospmgmt.repository.DoctorRepository;
import com.genc.hospmgmt.service.PatientService;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private PatientService patientService;
    @Autowired private MedicalRecordService medicalRecordService;
    @Autowired private DoctorService doctorService;
    @Autowired private AppointmentService appointmentService;
    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private DoctorRepository doctorRepository;
    
 // This ensures these variables exist even if they are empty
    @ModelAttribute
    public void addDefaultAttributes(Model model) {
        Pageable defaultPage = PageRequest.of(0, 10);
        
        // If the model doesn't already have these (from a specific GetMapping),
        // add an empty/default page to prevent Thymeleaf from crashing.
        if (!model.containsAttribute("medicalRecordPage")) {
            model.addAttribute("medicalRecordPage", medicalRecordService.getAllRecords(defaultPage));
        }
        if (!model.containsAttribute("patientPage")) {
            model.addAttribute("patientPage", patientService.getAllPatients(defaultPage));
        }
        if (!model.containsAttribute("doctorPage")) {
            model.addAttribute("doctorPage", doctorService.getAllDoctors(defaultPage));
        }
    }
    

    @GetMapping("/patients")
    public String viewPatients(Model model, 
                               @RequestParam(defaultValue = "0") int page, // Default to page 0
                               @RequestParam(defaultValue = "10") int size,
                               @RequestParam(defaultValue = "patientId") String sortField, // Default sort field
                               @RequestParam(defaultValue = "asc") String sortDir) { // Default sort direction) { // Default to 10 items per page
        
    	// 1. Determine sorting direction and create Sort object
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? 
                    Sort.by(sortField).ascending() : 
                    Sort.by(sortField).descending();
    	
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Patient> patientPage = patientService.getAllPatients(pageable); // 🚨 New service method call

        model.addAttribute("activePage", "patients");
        model.addAttribute("patientPage", patientPage); // Pass the Page object to the model
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", patientPage.getTotalPages());
        
     // 3. Pass sorting parameters to the view for link creation
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        // Utility variable to easily reverse the current sort direction in the view
        model.addAttribute("reverseSortDir", sortDir.equalsIgnoreCase("asc") ? "desc" : "asc");
        //model.addAttribute("patients", patientPage.getContent()); // Pass the list content for iteration
        Pageable recordDefault = PageRequest.of(0, 10);
        model.addAttribute("medicalRecordPage", medicalRecordService.getAllRecords(recordDefault));
        return "index";
    }
    
    
    @PostMapping("/patients/save")
    public String savePatient(@ModelAttribute("patient") Patient patient) {
        if (patient.getPatientId() != null) {
            // --- UPDATE LOGIC ---
            Patient existingPatient = patientService.getPatientDetails(patient.getPatientId());
            
            existingPatient.setName(patient.getName());
            existingPatient.setAge(patient.getAge());
            existingPatient.setEmail(patient.getEmail());
            existingPatient.setGender(patient.getGender());
            existingPatient.setContactNumber(patient.getContactNumber());
            existingPatient.setAddress(patient.getAddress());

            // Only encode and update password if a new one is provided in the form
            if (patient.getPassword() != null && !patient.getPassword().isEmpty()) {
                existingPatient.setPassword(passwordEncoder.encode(patient.getPassword()));
            }
            
            patientService.savePatient(existingPatient);
        } else {
            // --- CREATE LOGIC ---
            // Encode password for new patient registration
            if (patient.getPassword() != null && !patient.getPassword().isEmpty()) {
                patient.setPassword(passwordEncoder.encode(patient.getPassword()));
            }
            patientService.savePatient(patient);
        }
        return "redirect:/admin/patients";
    }
    
//    @PostMapping("/index")
//    public String show() {
//    	return "index";
//    }
    
    @PostMapping("/update/{id}")
    public String updatePatientProfile(@PathVariable Integer id, @ModelAttribute Patient patient) {
        patientService.updatePatientProfile(id, patient);
        return "redirect:/admin/patients"; 
    }
    @GetMapping("/patients/delete/{id}")
    public String deletePatient(@PathVariable Integer id) {
        patientService.deletePatient(id);
        return "redirect:/admin/patients";
    }
    // EDIT Patient (Fetches data and shows it in a view/modal)
    @GetMapping("/patients/edit/{id}")
    public String editPatient(@PathVariable Integer id, Model model) {
        Patient patient = patientService.getPatientDetails(id);
        model.addAttribute("patient", patient);
        model.addAttribute("activePage", "patients");
        model.addAttribute("patients", patientService.getAllPatients());
        return "index";
    }
    
    @GetMapping("/records")
    public String viewRecords(Model model,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              @RequestParam(defaultValue = "recordId") String sortField,
                              @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                    Sort.by(sortField).ascending() :
                    Sort.by(sortField).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<MedicalRecord> recordPage = medicalRecordService.getAllRecords(pageable); // 🚨 NEW SERVICE METHOD

        model.addAttribute("activePage", "records");
        model.addAttribute("medicalRecordPage", recordPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", recordPage.getTotalPages());
        
        // Sorting fields for the view
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equalsIgnoreCase("asc") ? "desc" : "asc");
        
        // Retain for the Add Record Modal (if needed)
        model.addAttribute("patients", patientService.getAllPatients());
        model.addAttribute("doctors", doctorService.getAllDoctors());
        
        return "index";
    }
    
    
    @GetMapping("/records/search")
    public String searchRecords(@RequestParam("keyword") String keyword, Model model) {
        model.addAttribute("activePage", "records");
        model.addAttribute("keyword", keyword);
        
        // 1. Fetch search results as a List
        List<MedicalRecord> results = medicalRecordService.searchMedicalRecords(keyword);
        
        // 2. Wrap the List in a PageImpl so the .content call in HTML works
        Page<MedicalRecord> recordPage = new PageImpl<>(results);
        model.addAttribute("medicalRecordPage", recordPage);
        
        // 3. REQUIRED: Add these or the "Add Record" modal will crash the page
        model.addAttribute("patients", patientService.getAllPatients());
        model.addAttribute("doctors", doctorService.getAllDoctors());
        
        // 4. Add default paging/sorting variables so the fragment links don't fail
        model.addAttribute("currentPage", 0);
        model.addAttribute("totalPages", recordPage.getTotalPages());
        model.addAttribute("sortField", "recordId");
        model.addAttribute("sortDir", "asc");
        model.addAttribute("reverseSortDir", "desc");
        
        return "index"; 
    }
    
    @GetMapping("/doctors/save")
    public void editDoctor(Doctor doctor) {
        if (doctor.getDoctorId() != null) {
            // Update Logic: Fetch existing record to preserve fields not in the form
            Doctor existingDoctor = doctorRepository.findById(doctor.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));
            
            existingDoctor.setName(doctor.getName());
            existingDoctor.setSpecialization(doctor.getSpecialization());
            existingDoctor.setContactNumber(doctor.getContactNumber());
            existingDoctor.setEmail(doctor.getEmail());
            existingDoctor.setAvailability(doctor.getAvailability());
            
            // Only update password if a new one is provided
            if (doctor.getPassword() != null && !doctor.getPassword().isEmpty()) {
                existingDoctor.setPassword(doctor.getPassword());
            }
            
            doctorRepository.save(existingDoctor);
        } else {
            // Create Logic
            doctorRepository.save(doctor);
        }
    }
    
    @GetMapping("/records/delete/{id}")
    public String deleteMedicalRecord(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            medicalRecordService.deleteRecord(id);
            redirectAttributes.addFlashAttribute("message", "Medical record deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting record: " + e.getMessage());
        }
        return "redirect:/admin/records";
    }
    
 // Inside com.genc.hospmgmt.controllers.AdminController.java

    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        model.addAttribute("activePage", "dashboard");
        model.addAttribute("totalPatients", patientService.countPatients());
        model.addAttribute("totalRecords", medicalRecordService.countRecords());
        model.addAttribute("totalDoctors", doctorService.countDoctors()); 
        model.addAttribute("totalAppointments", appointmentService.countAppointments());
        model.addAttribute("todaysAppointments", appointmentService.countTodaysAppointments());
        long confirmed = appointmentRepository.countByStatus(Appointment.Status.CONFIRMED);
        long completed = appointmentRepository.countByStatus(Appointment.Status.COMPLETED);
        long cancelled = appointmentRepository.countByStatus(Appointment.Status.CANCELLED);
        
        // Pass the counts as a list to the frontend
        model.addAttribute("statusData", List.of(confirmed, completed, cancelled));
        
        // 🚨 CRITICAL FIX: Add required Doctor Paging/Sorting variables for robustness
        // This uses the same logic as the viewDoctors method, but for the first page
      //  Pageable pageable = PageRequest.of(0, 10, Sort.by("doctorId").ascending());
        
//        model.addAttribute("doctorPage", doctorService.getAllDoctors(pageable));
//        model.addAttribute("currentPage", 0);
//        model.addAttribute("sortField", "doctorId");
//        model.addAttribute("sortDir", "asc");
//        model.addAttribute("reverseSortDir", "desc");
//        model.addAttribute("availabilities", Doctor.Availability.values());
//        model.addAttribute("doctors", doctorService.getAllDoctors()); // Full list for dropdown
//        model.addAttribute("patients", patientService.getAllPatients());
//        model.addAttribute("statuses", Appointment.Status.values());

        return "index";
    }
//    @PostMapping("/dashboard")
//    public String showDashboard1(Model model) {
//        model.addAttribute("activePage", "dashboard");
//        model.addAttribute("totalPatients", patientService.countPatients());
//        model.addAttribute("totalRecords", medicalRecordService.countRecords());
//        model.addAttribute("totalDoctors", doctorService.countDoctors()); 
//        model.addAttribute("totalAppointments", appointmentService.countAppointments());
//        model.addAttribute("todaysAppointments", appointmentService.countTodaysAppointments());
//        long confirmed = appointmentRepository.countByStatus(Appointment.Status.CONFIRMED);
//        long completed = appointmentRepository.countByStatus(Appointment.Status.COMPLETED);
//        long cancelled = appointmentRepository.countByStatus(Appointment.Status.CANCELLED);
//        //long pending = appointmentRepository.countByStatus(Appointment.Status.PENDING);
//
//        // Pass the counts as a list to the frontend
//        model.addAttribute("statusData", List.of(confirmed, completed, cancelled));
//        
//        model.addAttribute("activePage", "dashboard");
//        return "index";
//    }
    
//    @GetMapping("/doctors")
//    public String viewDoctors(Model model) {
//
//        // Doctor data (primary for this page)
//        List<Doctor> doctors = doctorService.getAllDoctors(); 
//        model.addAttribute("doctors", doctors);
//        model.addAttribute("availabilities", Doctor.Availability.values());
//        
//        // APPOINTMENT MODAL DATA (Must be present to prevent crash)
//        // Even though we are on the Doctor page, the Appointment modal likely exists in index.html
//        model.addAttribute("patients", patientService.getAllPatients());
//        model.addAttribute("statuses", Appointment.Status.values()); 
//        
//        model.addAttribute("activePage", "doctors");
//        return "index";
//    }
 // Inside com.genc.hospmgmt.controllers.AdminController.java

    @GetMapping("/doctors")
    public String viewDoctors(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "doctorId") String sortField,
        @RequestParam(defaultValue = "asc") String sortDir,
        Model model) {

        model.addAttribute("activePage", "doctors");
        
        // Logic for Sorting
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortField).ascending() : Sort.by(sortField).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        // Fetch the paginated data
        Page<Doctor> doctorPage = doctorService.getAllDoctors(pageable); // Uses DoctorService.java getAllDoctors(Pageable)

        // Add attributes to the model
        model.addAttribute("doctorPage", doctorPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equalsIgnoreCase("asc") ? "desc" : "asc");
        
        // Data required by the Doctor modal and Appointment modal (if applicable)
        model.addAttribute("availabilities", Doctor.Availability.values());
        model.addAttribute("doctors", doctorService.getAllDoctors()); // Keep full list for Appointment Modal
        model.addAttribute("patients", patientService.getAllPatients()); // Keep full list for Appointment Modal
        model.addAttribute("statuses", Appointment.Status.values()); // Keep for Appointment Modal

        return "index";
    }

    // NOTE: You must ensure your existing methods (like the main dashboard view) 
    // still add model.addAttribute("doctors", doctorService.getAllDoctors()); 
    // because the Appointment Modal requires the full, unpaged list for the dropdown.

 // Save or Update Doctor
 // 1. Ensure PasswordEncoder is autowired at the top of your Controller
    @Autowired 
    private PasswordEncoder passwordEncoder;

    @PostMapping("/doctors/save")
    public String saveDoctor(@ModelAttribute Doctor doctor) {
        if (doctor.getDoctorId() != null) {
            // --- UPDATE LOGIC ---
            Doctor existingDoctor = doctorService.getDoctorById(doctor.getDoctorId());
            
            existingDoctor.setName(doctor.getName());
            existingDoctor.setSpecialization(doctor.getSpecialization());
            existingDoctor.setContactNumber(doctor.getContactNumber());
            existingDoctor.setEmail(doctor.getEmail());
            existingDoctor.setAvailability(doctor.getAvailability());
            
            // Only update and encode password if a new one is typed in the form
            if (doctor.getPassword() != null && !doctor.getPassword().isEmpty()) {
                String encodedPassword = passwordEncoder.encode(doctor.getPassword());
                existingDoctor.setPassword(encodedPassword);
            }

            doctorService.saveDoctor(existingDoctor);
        } else {
            // --- CREATE LOGIC ---
            // CRITICAL: Encode the password for the new doctor
            if (doctor.getPassword() != null && !doctor.getPassword().isEmpty()) {
                doctor.setPassword(passwordEncoder.encode(doctor.getPassword()));
            }
            doctorService.saveDoctor(doctor);
        }
        return "redirect:/admin/doctors";
    }

    // Delete Doctor
    @GetMapping("/doctors/delete/{id}")
    public String deleteDoctor(@PathVariable("id") Integer id) {
        doctorService.deleteDoctor(id);
        return "redirect:/admin/doctors";
    }

//    @GetMapping("/appointments")
//    public String viewAppointments(Model model) {
//        
//        // Appointment data (Primary for this page)
//        List<Appointment> appointments = appointmentService.getAllAppointments(); 
//
//        model.addAttribute("activePage", "appointments");
//        model.addAttribute("appointments", appointments); // Renamed from appointmentPage to appointments
//        
//        // Appointment Modal Data (Required)
//        model.addAttribute("patients", patientService.getAllPatients());
//        model.addAttribute("doctors", doctorService.getAllDoctors());
//        model.addAttribute("statuses", Appointment.Status.values());
//        
//        // Add dummy sorting/paging attributes for robustness in index.html links
//        model.addAttribute("currentPage", 0);
//        model.addAttribute("sortField", "appointmentDate");
//        model.addAttribute("sortDir", "desc");
//        model.addAttribute("reverseSortDir", "asc");
//        
//        return "index";
//    }
    
    @GetMapping("/appointments")
    public String viewAppointments(Model model,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(defaultValue = "appointmentDate") String sortField,
                                   @RequestParam(defaultValue = "desc") String sortDir) { // Default sort by date descending

        // 1. Determine sorting direction and create Sort object
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? 
                    Sort.by(sortField).ascending() : 
                    Sort.by(sortField).descending();
    	
        Pageable pageable = PageRequest.of(page, size, sort);
        // Assuming appointmentService has a paged method:
        Page<Appointment> appointmentPage = appointmentService.getAllAppointments(pageable); 

        model.addAttribute("activePage", "appointments");
        model.addAttribute("appointmentPage", appointmentPage); // Pass the Page object
        model.addAttribute("currentPage", page);

        // Pass sorting parameters to the view for link creation
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equalsIgnoreCase("asc") ? "desc" : "asc");
        
        // Appointment Modal Data (Required) - Must be full lists for dropdowns
        model.addAttribute("patients", patientService.getAllPatients());
        model.addAttribute("doctors", doctorService.getAllDoctors());
        model.addAttribute("statuses", Appointment.Status.values());
        
        // Add paginated Doctor and Patient data for robust links/checks on hidden tabs
        Pageable pageableDefault = PageRequest.of(0, 10, Sort.by("patientId").ascending());
        Pageable docPageableDefault = PageRequest.of(0, 10, Sort.by("doctorId").ascending());
        model.addAttribute("patientPage", patientService.getAllPatients(pageableDefault));
        model.addAttribute("doctorPage", doctorService.getAllDoctors(docPageableDefault));
        model.addAttribute("availabilities", Doctor.Availability.values());
        
        return "index";
    }

    @PostMapping("/appointments/save")
    public String saveAppointment(@ModelAttribute Appointment appointment) {
        appointmentService.saveAppointment(appointment);
        return "redirect:/admin/appointments";
    }

    @GetMapping("/appointments/delete/{id}")
    public String deleteAppointment(@PathVariable Integer id) {
        appointmentService.deleteAppointment(id);
        return "redirect:/admin/appointments";
    }
    @GetMapping("/appointments/search")
    public String searchAppointments(@RequestParam("keyword") String keyword, Model model) {
        model.addAttribute("activePage", "appointments");
        model.addAttribute("keyword", keyword);
        
        // 1. Fetch the search results as a List from your service
        List<Appointment> results = appointmentService.searchAppointments(keyword);
        
        // 2. Wrap the List in a PageImpl object 
        // This is the CRITICAL fix. It prevents the "Property 'content' not found on null" error.
        Page<Appointment> appointmentPage = new PageImpl<>(results);
        model.addAttribute("appointmentPage", appointmentPage); 
        
        // 3. Populate Modal Data (Dropdowns)
        // If these are missing, the "Add Appointment" modal in your index.html will crash
        model.addAttribute("patients", patientService.getAllPatients());
        model.addAttribute("doctors", doctorService.getAllDoctors());
        model.addAttribute("statuses", Appointment.Status.values());
        
        // 4. Set Paging/Sorting defaults for the UI fragments
        model.addAttribute("currentPage", 0);
        model.addAttribute("totalPages", appointmentPage.getTotalPages());
        model.addAttribute("sortField", "appointmentDate");
        model.addAttribute("sortDir", "desc");
        model.addAttribute("reverseSortDir", "asc");

        // 5. Populate other tab data (to prevent background crashes)
        Pageable pageableDefault = PageRequest.of(0, 10);
        model.addAttribute("patientPage", patientService.getAllPatients(pageableDefault));
        model.addAttribute("doctorPage", doctorService.getAllDoctors(pageableDefault));
        model.addAttribute("medicalRecordPage", medicalRecordService.getAllRecords(pageableDefault));
        model.addAttribute("availabilities", Doctor.Availability.values());

        return "index";
    }
}