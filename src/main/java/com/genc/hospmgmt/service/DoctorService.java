package com.genc.hospmgmt.service;


import java.util.List;
import java.util.Optional;

//import org.hibernate.query.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.genc.hospmgmt.entity.Doctor;
import com.genc.hospmgmt.entity.Patient;
import com.genc.hospmgmt.repository.AppointmentRepository;
import com.genc.hospmgmt.repository.DoctorRepository;

@Service
public class DoctorService {
    @Autowired private DoctorRepository doctorRepo;
 
    public List<Doctor> getAllDoctors() { return doctorRepo.findAll(); }
    public void saveDoctor(Doctor doctor) { doctorRepo.save(doctor); }
//    public void deleteDoctor(Integer id) { doctorRepo.deleteById(id); }
    public long countDoctors() { return doctorRepo.count(); }
    @Transactional
    public void deleteDoctor(Integer id) {
        if (doctorRepo.existsById(id)) {
            doctorRepo.deleteById(id);
        }
    }
    private final DoctorRepository doctorRepository;
    private final PasswordEncoder passwordEncoder;
 
    /**
     * Constructor injection for required dependencies.
     * @param doctorRepository The JPA repository for Doctor entities.
     * @param passwordEncoder The BCryptPasswordEncoder bean from SecurityConfig.
     */
    public DoctorService(DoctorRepository doctorRepository, PasswordEncoder passwordEncoder) {
        this.doctorRepository = doctorRepository;
        this.passwordEncoder = passwordEncoder;
    }
    public Doctor registerDoctor(Doctor doctor) {
    	//String plainPassword = doctor.getPassword();
        // 1. Check if a doctor with this email already exists (Optional but good practice)
        if (doctorRepository.findByEmail(doctor.getEmail()).isPresent()) {
            throw new IllegalStateException("Doctor with email " + doctor.getEmail() + " already exists.");
        }
        // 2. CRITICAL STEP: Encode the plain password
        String encodedPassword = passwordEncoder.encode(doctor.getPassword());
        doctor.setPassword(encodedPassword);
        // 3. Save the Doctor entity
        return doctorRepository.save(doctor);
    }
    /**
     * Finds a doctor by their email address.
     * Used by the CustomUserDetailsService to load user data.
     */
    public Optional<Doctor> findDoctorByEmail(String email) {
        return doctorRepository.findByEmail(email);
    }
 
    // Add other business logic methods for doctors here (e.g., findAllDoctors, updateDoctorProfile, etc.)
    
    public Doctor getDoctorByEmail(String email) {
        return doctorRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Doctor not found with email: " + email));
    }
    
    @Autowired
    private AppointmentRepository appointmentRepository;

    public List<Patient> getPatientsByDoctorId(Integer doctorId) {
        // This returns the List<Patient> entities linked to this doctor
        return appointmentRepository.findPatientsByDoctorId(doctorId);
    }
   

    /**
     * Fetches a Page of Doctor entities.
     * Used for the Doctor Management table to support pagination and sorting.
     */
    public Page<Doctor> getAllDoctors(Pageable pageable) {
        return doctorRepo.findAll(pageable); 
    }
 // THIS IS THE MISSING METHOD THAT CAUSED THE ERROR
    public Doctor getDoctorById(Integer id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found with id: " + id));
    }
    
    

}
