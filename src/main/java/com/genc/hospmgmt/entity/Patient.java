package com.genc.hospmgmt.entity;
 
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.*;
//import lombok.Data;
 
@Entity
@Table(name = "Patient")
public class Patient implements UserDetails {
	private static final long serialVersionUID = 1L;
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    private Integer patientId;
    @Column(name = "name")
    private String name;
 
    @Column(name = "age")
    private Integer age;
//    email,address,password
    private String email;
  //  @Column(nullable=false)
    private String password;
 
    @Column(name = "gender")
    private String gender;
 
    
    private String contactNumber;
 
    @Column(name = "address")
    private String address;
    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Bill> bills;
    public Patient() {}
    public String getEmail() {
		return email;
	}
 
	public void setEmail(String email) {
		this.email = email;
	}
 
	public String getPassword() {
		return password;
	}
 
	public void setPassword(String password) {
		this.password = password;
	}
 
	//    private String address;
	
 
    public Integer getPatientId() {
		return patientId;
	}
 
	public void setPatientId(Integer patientId) {
		this.patientId = patientId;
	}
 
	public String getName() {
		return name;
	}
 
	public void setName(String name) {
		this.name = name;
	}
 
	public Integer getAge() {
		return age;
	}
 
	public void setAge(Integer age) {
		this.age = age;
	}
 
	public String getGender() {
		return gender;
	}
 
	public void setGender(String gender) {
		this.gender = gender;
	}
 
	public String getContactNumber() {
		return contactNumber;
	}
 
	public void setContactNumber(String contactNumber) {
		this.contactNumber = contactNumber;
	}
 
	public String getAddress() {
		return address;
	}
 
	public void setAddress(String address) {
		this.address = address;
	}
	@OneToMany(mappedBy = "patient", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Appointment> appointments;
 
    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MedicalRecord> medicalRecords;
    public List<Appointment> getAppointments() { return appointments; }
   // public void setAppointments(List<Appointment> appointments) { this.appointments = appointments; }
 
    public List<MedicalRecord> getMedicalRecords() { return medicalRecords; }
   // public void setMedicalRecords(List<MedicalRecord> medicalRecords) { this.medicalRecords = medicalRecords; }

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		// TODO Auto-generated method stub
		return List.of(new SimpleGrantedAuthority("ROLE_PATIENT"));
		 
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
	// 1. Safe Setter for Bills
    public void setBills(List<Bill> bills) {
        if (this.bills == null) {
            this.bills = bills;
        } else {
            this.bills.clear();
            if (bills != null) {
                this.bills.addAll(bills);
            }
        }
    }

    // 2. Safe Setter for Appointments
    public void setAppointments(List<Appointment> appointments) {
        if (this.appointments == null) {
            this.appointments = appointments;
        } else {
            this.appointments.clear();
            if (appointments != null) {
                this.appointments.addAll(appointments);
            }
        }
    }

    // 3. Safe Setter for Medical Records
    public void setMedicalRecords(List<MedicalRecord> medicalRecords) {
        if (this.medicalRecords == null) {
            this.medicalRecords = medicalRecords;
        } else {
            this.medicalRecords.clear();
            if (medicalRecords != null) {
                this.medicalRecords.addAll(medicalRecords);
            }
        }
    }
}