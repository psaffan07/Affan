package com.genc.hospmgmt.controllers;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.genc.hospmgmt.service.*;
import com.genc.hospmgmt.entity.Appointment;
import com.genc.hospmgmt.entity.Doctor;
import com.genc.hospmgmt.entity.MedicalRecord;
import com.genc.hospmgmt.entity.Patient;
import com.genc.hospmgmt.repository.DoctorRepository;
import com.genc.hospmgmt.repository.PatientRepository;

@Controller
@RequestMapping("/doctor")
public class DoctorController {

    @Autowired private AppointmentService appointmentService;
    @Autowired private PatientService patientService;
    @Autowired private MedicalRecordService medicalRecordService;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private PatientRepository patientRepository;
    @Autowired private DoctorService doctorService;
    

    // View My Appointments
    @GetMapping("/appointments")
    public String viewDoctorAppointments(Model model, Authentication authentication) {
        String email = authentication.getName();
        // Fetch only this doctor's appointments
        List<Appointment> list = appointmentService.getAppointmentsByDoctorEmail(email);
        model.addAttribute("appointments", list);
        return "doctor-appointments";
    }

    // View All Patients (To access their records)
//    @GetMapping("/patients")
//    public String viewAllPatients(Model model) {
//        // Doctors view all patients to find the one they need
//        model.addAttribute("patients", patientService.getAllPatients());
//        return "patient-records"; 
//    }
    @GetMapping("/patients")
    public String viewMyPatients(Model model, Principal principal) {
        // 1. Get the logged-in Doctor's details
        String email = principal.getName();
        Doctor currentDoctor = doctorRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        // 2. Fetch only patients who have appointments with THIS doctor
        List<Patient> myPatients = doctorService.getPatientsByDoctorId(currentDoctor.getDoctorId());

        // 3. Add to model
        model.addAttribute("patients", myPatients);
        
        return "patient-records"; 
    }
    @GetMapping("/patient-history/{id}")
    public String viewPatientHistory(@PathVariable("id") Integer id, Model model) {
        // Fetch patient details
        Patient patient = patientService.getPatientDetails(id);
        // Fetch records using your repository method: findByPatientPatientId
        List<MedicalRecord> records = medicalRecordService.getRecordsByPatientId(id);
        
        model.addAttribute("patient", patient);
        model.addAttribute("records", records);
        return "patient-history-detail";
    }
//    @GetMapping("/patient-history/{id}")
//    public String viewPatientHistory(@PathVariable("id") Integer id, Model model, Principal principal) {
//        
//        // 1. Identify the logged-in Doctor
//        String email = principal.getName();
//        Doctor currentDoctor = doctorRepository.findByEmail(email)
//                .orElseThrow(() -> new RuntimeException("Doctor not found"));
//
//        // 2. Fetch patient details (to show name, age, etc. at the top)
//        Patient patient = patientService.getPatientDetails(id);
//        
//        // 3. Fetch ONLY records associated with THIS doctor and THIS patient
//        List<MedicalRecord> records = medicalRecordService.getRecordsByPatientAndDoctor(id, currentDoctor.getDoctorId());
//        
//        model.addAttribute("patient", patient);
//        model.addAttribute("records", records);
//        
//        return "patient-history-detail";
//    }
    
    @GetMapping("/appointments/consult/{id}")
    public String showConsultationForm(@PathVariable("id") Integer id, Model model) {
        // 1. Find the appointment by ID
        Appointment appointment = appointmentService.getById(id);
        
        // 2. Add it to the model so the form knows which patient/appointment we are treating
        model.addAttribute("appointment", appointment);
        
        // 3. Create a blank MedicalRecord object for the form to fill out
        model.addAttribute("medicalRecord", new MedicalRecord());
        
        return "consultation-form"; // This must match your next HTML filename
    }
   
    // ... other imports

    @PostMapping("/save-consultation")
    public String saveConsultation(@RequestParam("patientId") Integer patientId,
            @RequestParam("appointmentId") Integer appointmentId,
            @RequestParam("diagnosis") String diagnosis,
            @RequestParam("prescription") String prescription,
            Principal principal) { // Added Principal to get logged-in user

        // 1. Get the current logged-in Doctor
        // Assuming your doctor's username/email is stored in the Security Principal
        String currentEmail = principal.getName();
        Doctor currentDoctor = doctorService.getDoctorByEmail(currentEmail);

        // 2. Create and Save the Medical Record
        MedicalRecord record = new MedicalRecord();
        record.setPatient(patientService.getPatientById(patientId));
        
        // THE FIX: Set the doctor who is performing the consultation
        record.setDoctor(currentDoctor); 
        
        record.setDiagnosis(diagnosis);
        record.setPrescription(prescription);
        record.setVisitDate(LocalDate.now()); 
        
        // This will now succeed because doctor is no longer null
        medicalRecordService.saveRecord(record);

        // 3. Update Appointment Status to COMPLETED
        Appointment appointment = appointmentService.getById(appointmentId);
        appointment.setStatus(Appointment.Status.COMPLETED);
        appointmentService.saveAppointment(appointment);

        // 4. Redirect back
        return "redirect:/doctor/appointments?success=consulted";
    }
   
    
}