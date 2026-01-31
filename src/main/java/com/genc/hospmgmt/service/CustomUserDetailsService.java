package com.genc.hospmgmt.service;
 
import com.genc.hospmgmt.entity.Admin;
import com.genc.hospmgmt.repository.AdminRepository;
import com.genc.hospmgmt.repository.DoctorRepository;

import com.genc.hospmgmt.repository.PatientRepository;

import java.util.Collections;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.core.authority.SimpleGrantedAuthority; // Required import
import org.springframework.security.core.userdetails.User; // Required import

import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.security.core.userdetails.UserDetailsService;

import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;
 
@Service

public class CustomUserDetailsService implements UserDetailsService {
 
    private final PatientRepository patientRepository;

    private final DoctorRepository doctorRepository;
    @Autowired
    private AdminRepository adminRepository;
    // Constructor injection for repositories

    public CustomUserDetailsService(PatientRepository patientRepository, DoctorRepository doctorRepository) {

        this.patientRepository = patientRepository;

        this.doctorRepository = doctorRepository;

    }
 
    /**

     * Loads the user by email (which Spring Security calls "username").

     * Tries Patient first, then Doctor.

     */

    @Override

    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

    	Optional<Admin> adminOptional = adminRepository.findByEmail(email);
        if (adminOptional.isPresent()) {
            Admin admin = adminOptional.get();
            
            // Manually create a Spring Security User object and assign ROLE_ADMIN
            return new User(
                admin.getEmail(), 
                admin.getPassword(), 
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"))
            );
        }

        // 3. Fall back to existing Patient/Doctor Optional chaining
        return patientRepository.findByEmail(email)
                .map(patient -> (UserDetails) patient)
                .or(() -> doctorRepository.findByEmail(email)
                        .map(doctor -> (UserDetails) doctor))
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
    }

}

 