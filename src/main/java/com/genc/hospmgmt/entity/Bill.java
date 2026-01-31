package com.genc.hospmgmt.entity;

import java.time.LocalDate;



import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Bill {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer billId; // [cite: 96]
//    private Integer patientId; // [cite: 97]
    private Double amount; // [cite: 98]
    private LocalDate billDate; // [cite: 99]
    @Enumerated(EnumType.STRING)
    private BillStatus status; // PENDING, PAID [cite: 100]
    
 // In Bill.java
    @ManyToOne
    @JoinColumn(name = "doctorId")
    private Doctor doctor; // This replaces the String doctorName
    
    @ManyToOne
    @JoinColumn(name = "patientId") // Links to Patient table
    private Patient patient;
    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }

    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor doctor) { this.doctor = doctor; }
    // Getters and Setters
	public Integer getBillId() {
		return billId;
	}
	public void setBillId(Integer billId) {
		this.billId = billId;
	}
//	public Integer getPatientId() {
//		return patientId;
//	}
//	public void setPatientId(Integer patientId) {
//		this.patientId = patientId;
//	}
	public Double getAmount() {
		return amount;
	}
	public void setAmount(Double amount) {
		this.amount = amount;
	}
	public LocalDate getBillDate() {
		return billDate;
	}
	public void setBillDate(LocalDate billDate) {
		this.billDate = billDate;
	}
	public BillStatus getStatus() {
		return status;
	}
	public void setStatus(BillStatus status) {
		this.status = status;
	}
}