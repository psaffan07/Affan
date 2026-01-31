package com.genc.hospmgmt.entity;
 
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.springframework.data.annotation.CreatedDate;
 
@Entity
@Table(name = "Appointment")
public class Appointment {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer appointmentId;
 
    @ManyToOne
    @JoinColumn(name = "patientId")
    private Patient patient;
 
    @ManyToOne
    @JoinColumn(name = "doctorId")
    private Doctor doctor; // Or User, depending on your class name
 
 // In com.genc.hospmgmt.entity.Appointment
    @Column(name = "appointment_date")
    @org.springframework.format.annotation.DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate appointmentDate;
    
    //@CreatedDate
    @Column(nullable=false)
    private LocalTime timeSlot;
    public LocalTime getTimeSlot() {
		return timeSlot;
	}
	public void setTimeSlot(LocalTime timeSlot) {
		this.timeSlot = timeSlot;
	}
	private String message;
    private String category;
 
    public String getCategory() {
		return category;
	}
	public void setCategory(String category) {
		this.category = category;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	@Enumerated(EnumType.STRING)
    private Status status;
 
    public enum Status {
        CONFIRMED("Confirmed"),
        CANCELLED("Cancelled"),
        COMPLETED("Completed");
//        PENDING("Pending");

        private final String displayName;
        Status(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }
 
    // Getters and Setters
    public Integer getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Integer appointmentId) { this.appointmentId = appointmentId; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor doctor) { this.doctor = doctor; }
    public LocalDate getAppointmentDate() { return appointmentDate; }
    public void setAppointmentDate(LocalDate appointmentDate) { this.appointmentDate = appointmentDate; }
  
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}