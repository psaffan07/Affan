package com.genc.hospmgmt.service;

import com.genc.hospmgmt.entity.Appointment;
//import com.genc.hospmgmt.entity.Appointment;
import com.genc.hospmgmt.repository.AppointmentRepository;

import java.time.LocalDate;
import java.util.List;

//import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    public void saveAppointment(Appointment appointment) {
        // Sets default status if not present
    	
        
        appointmentRepository.save(appointment);
    }
    
    
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    public void deleteById(Integer id) {
    	appointmentRepository.deleteById(id);
    }
    
    // For Update:
    public Appointment getById(Integer id) {
        return appointmentRepository.findById(id).orElse(null);
    }
    
    public void deleteAppointment(Integer id) { appointmentRepository.deleteById(id); }
    public List<Appointment> searchAppointments(String keyword) {
        return appointmentRepository.searchAppointments(keyword);
    }
    public long countAppointments() {
        return appointmentRepository.count();
    }
 
    public long countTodaysAppointments() {
        return appointmentRepository.findAll().stream()
            .filter(a -> a.getAppointmentDate().equals(LocalDate.now()))
            .count();
    }
    public List<Appointment> getAppointmentsByDoctorEmail(String email) {
        return appointmentRepository.findByDoctorEmail(email);
    }
    public List<Appointment> findByDate(LocalDate date) {
        return appointmentRepository.findByAppointmentDate(date);
    }
    public Page<Appointment> getAllAppointments(Pageable pageable) {
        return appointmentRepository.findAll(pageable);
    }

	
}