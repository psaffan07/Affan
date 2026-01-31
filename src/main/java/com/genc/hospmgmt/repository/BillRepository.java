package com.genc.hospmgmt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.genc.hospmgmt.entity.Bill;
import com.genc.hospmgmt.entity.Patient;
//import com.genc.hospmgmt.entity.Doctor;
//import com.genc.hospmgmt.entity.Patient;

@Repository
public interface BillRepository extends JpaRepository<Bill, Integer> {
    // Standard CRUD operations for Bill table [cite: 160]
	List<Bill> findByPatient(Patient patientId);
//	List<Bill> findByDoctorDoctorId(Doctor doctorId);
//	List<Bill> findByPatient_PatientId(Patient patientId);
}
