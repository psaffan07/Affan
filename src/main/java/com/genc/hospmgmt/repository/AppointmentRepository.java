package com.genc.hospmgmt.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.genc.hospmgmt.entity.Appointment;
import com.genc.hospmgmt.entity.Patient;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {
	
	@Query("SELECT a FROM Appointment a WHERE " +
		       "LOWER(a.patient.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
		       "LOWER(a.doctor.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
		List<Appointment> searchAppointments(@Param("keyword") String keyword);
	   
	 // Find appointments specifically for the logged-in doctor
	    List<Appointment> findByDoctorEmail(String email);
	    List<Appointment> findByPatient(Patient patient);
	    long countByStatus(Appointment.Status status);
	    @Query("SELECT DISTINCT a.patient FROM Appointment a WHERE a.doctor.doctorId = :doctorId")
	    List<Patient> findPatientsByDoctorId(@Param("doctorId") Integer doctorId);
	    List<Appointment> findByAppointmentDate(LocalDate date);
}
