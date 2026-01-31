package com.genc.hospmgmt.repository;

//import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.genc.hospmgmt.entity.Patient;
@Repository

public interface PatientRepository extends JpaRepository<Patient, Integer> {
	Optional<Patient> findByEmail(String email);
	
	
}
