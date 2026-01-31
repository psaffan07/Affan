package com.genc.hospmgmt.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.genc.hospmgmt.entity.Patient;
import com.genc.hospmgmt.repository.PatientRepository;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PatientService {

    @Autowired
    private PatientRepository patientRepository;

    private final PasswordEncoder passwordEncoder; 
 
    // Constructor injection is preferred over @Autowired for fields
    public PatientService(PatientRepository patientRepository, PasswordEncoder passwordEncoder) {
        this.patientRepository = patientRepository;
        this.passwordEncoder = passwordEncoder;
    }
    

    public Patient registerPatient(Patient patient) {
    	String encodedPassword = passwordEncoder.encode(patient.getPassword());
        patient.setPassword(encodedPassword);
        return patientRepository.save(patient);
    }
 
    // Logic for GET ALL
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }
 
    // Logic for GET SINGLE (Used for Editing)
    public Patient getPatientDetails(Integer id) {
        return patientRepository.findById(id).orElse(null);
    }
 
    @Transactional
    public void updatePatientProfile(Integer id, Patient updatedData) {
        // 1. Fetch the original patient from DB
        Patient existingPatient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        // 2. Update basic fields
        existingPatient.setName(updatedData.getName());
        existingPatient.setEmail(updatedData.getEmail());
        existingPatient.setContactNumber(updatedData.getContactNumber());
        // ... add other fields like address, age, etc.

        // 3. Security Check: Handle Password Encoding
        if (updatedData.getPassword() != null && !updatedData.getPassword().isEmpty()) {
            existingPatient.setPassword(passwordEncoder.encode(updatedData.getPassword()));
        }

        // 4. Save (In @Transactional methods, the save happens automatically at the end)
        patientRepository.save(existingPatient);
    }
    
    //delete patient
    @Transactional
    public void deletePatient(Integer id) {
        if (!patientRepository.existsById(id)) {
            throw new RuntimeException("Patient not found");
        }
        patientRepository.deleteById(id);
    }
    
 // In com.genc.hospmgmt.service.PatientService

    public void savePatient(Patient patient) {
        // Check if the patient is new (ID is null) or existing (ID is present)
        if (patient.getPatientId() != null) {
            // --- It's an UPDATE: Must perform a merge to preserve existing collections ---

            // 1. Fetch the existing patient entity (including its appointments collection)
            Patient existingPatient = patientRepository.findById(patient.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient not found for update."));

            // 2. Copy the simple fields from the form submission ('patient') 
            //    to the managed entity ('existingPatient').
            
            existingPatient.setName(patient.getName());
            existingPatient.setEmail(patient.getEmail());
            existingPatient.setContactNumber(patient.getContactNumber());
            existingPatient.setAddress(patient.getAddress());
            // NOTE: DO NOT copy the appointments list!

            // 3. Save the managed entity. The collections are preserved.
            patientRepository.save(existingPatient); 
        } else {
            // --- It's a CREATE: Save the new patient directly ---
            patientRepository.save(patient);
        }
    }
    
    public Patient getById(Integer id) {
        return patientRepository.findById(id).orElse(null);
    }
    public Patient getPatientById(Integer id) { return patientRepository.findById(id).orElse(null); }
    
    public long countPatients() {
        return patientRepository.count();
    }
    

	public Patient addService(Patient patient) {
		// TODO Auto-generated method stub
		String encodedPassword = passwordEncoder.encode(patient.getPassword());
        patient.setPassword(encodedPassword);
		return patientRepository.save(patient);
	}
//	public Patient findByEmail(String email) {
//	    return patientRepository.findByEmail(email)
//	            .orElseThrow(() -> new RuntimeException("Patient not found with email: " + email));
//	}
	public Optional<Patient> findByEmail(String email) {
	    return patientRepository.findByEmail(email);
	}
	
	public Page<Patient> getAllPatients(Pageable pageable) {
	    // Assuming PatientRepository extends JpaRepository
	    return patientRepository.findAll(pageable);
	}
}
