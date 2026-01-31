package com.genc.hospmgmt.service;
 
import java.util.List;
 
import org.springframework.data.domain.Page; // 🚨 NEW IMPORT
import org.springframework.data.domain.Pageable; // 🚨 NEW IMPORT

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
 
import com.genc.hospmgmt.entity.MedicalRecord;
import com.genc.hospmgmt.repository.MedicalRecordRepository;
 
@Service
public class MedicalRecordService {
    @Autowired
    private MedicalRecordRepository repository;
 
    public List<MedicalRecord> getAllRecords() {
    	return repository.findAll(); 
    }
 
 // 🚨 NEW METHOD: Added for Pagination and Sorting
    public Page<MedicalRecord> getAllRecords(Pageable pageable) {
        // Spring Data JPA's JpaRepository automatically provides findAll(Pageable)
        return repository.findAll(pageable); 
    }
    
    public MedicalRecord getRecordById(int id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid record Id:" + id));
    }
 
    public void deleteRecord(int id) {
        repository.deleteById(id);
    }
    public void deleteRecord(Integer id) {
        repository.deleteById(id);
    }
    public MedicalRecord saveRecord(MedicalRecord record) {
        // JPA will automatically perform an 'update' if recordId exists, 
        // or an 'insert' if recordId is null.
        return repository.save(record);
    }
    public MedicalRecord getRecordById(Integer id) {
    	return repository.findById(id).orElse(null); 
    }
    public List<MedicalRecord> searchMedicalRecords(String keyword) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return repository.searchRecords(keyword);
        }
        return repository.findAll();
    }
    public long countRecords() {
        return repository.count();
    }
    public List<MedicalRecord> getRecordsByPatientId(Integer patientId) {
        // Assuming you have a findByPatient_PatientId method in your MedicalRecordRepository
        return repository.findByPatientPatientId(patientId);
    }
    public List<MedicalRecord> getRecordsByPatientAndDoctor(Integer patientId, Integer doctorId) {
        return repository.findByPatient_PatientIdAndDoctor_DoctorId(patientId, doctorId);
    }
}