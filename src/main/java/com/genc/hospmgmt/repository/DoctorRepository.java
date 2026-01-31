package com.genc.hospmgmt.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
 
import com.genc.hospmgmt.entity.Doctor;
 
@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Integer> {
	Doctor findByDoctorId(Integer doctorId);
	Optional<Doctor> findByEmail(String email);
	
}