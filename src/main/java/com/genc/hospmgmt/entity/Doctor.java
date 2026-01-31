package com.genc.hospmgmt.entity;
 
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.*;

import jakarta.persistence.*;
 
@Entity
@Table(name = "doctor")
public class Doctor implements UserDetails{
	private static final long serialVersionUID = 1L;
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer doctorId;
 
    private String name;
    private String specialization;
    private String contactNumber;
    private String email;
    @Column(nullable=false)
    private String password;
    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Bill> bills;
 
    public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	@Enumerated(EnumType.STRING)
    private Availability availability;
 
    // Inner Enum
    public enum Availability {
        AVAILABLE("Available"),
        ON_LEAVE("On Leave"),
        BUSY("Busy");
 
        private final String displayName;
        Availability(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }
 
    // Getters and Setters
    public Integer getDoctorId() { return doctorId; }
    public void setDoctorId(Integer doctorId) { this.doctorId = doctorId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Availability getAvailability() { return availability; }
    public void setAvailability(Availability availability) { this.availability = availability; }
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		// TODO Auto-generated method stub
		return List.of(new SimpleGrantedAuthority("ROLE_DOCTOR"));
	}
	@Override
	public String getUsername() {
		// TODO Auto-generated method stub
		return email;
	}
	@Override
	public boolean isAccountNonExpired() {
		// TODO Auto-generated method stub
		return true;
	}
	@Override
	public boolean isAccountNonLocked() {
		// TODO Auto-generated method stub
		return true;
	}
	@Override
	public boolean isCredentialsNonExpired() {
		// TODO Auto-generated method stub
		return true;
	}
	@Override
	public boolean isEnabled() {
		// TODO Auto-generated method stub
		return true;
	}
	public void setBills(List<Bill> bills) {
	    if (this.bills == null) {
	        // If the list is null, it's safe to initialize it
	        this.bills = bills;
	    } else {
	        // DO NOT DO: this.bills = bills; 
	        // This causes the "no longer referenced" error.
	        
	        // Instead, clear the existing list that Hibernate is tracking
	        this.bills.clear();
	        
	        if (bills != null) {
	            // Add the new bills into the existing tracked list
	            this.bills.addAll(bills);
	        }
	    }
	}
}