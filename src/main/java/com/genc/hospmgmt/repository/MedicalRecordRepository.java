package com.genc.hospmgmt.repository;
 
import java.util.List;
 
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
 
import com.genc.hospmgmt.entity.MedicalRecord;
 
@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Integer> {
    List<MedicalRecord> findByPatientPatientId(Integer patientId);
    @Query("SELECT r FROM MedicalRecord r WHERE " +
            "CAST(r.patient.patientId AS string) LIKE %:keyword% OR " +
            "LOWER(r.patient.name) LIKE LOWER(concat('%', :keyword, '%')) OR " +
            "LOWER(r.diagnosis) LIKE LOWER(concat('%', :keyword, '%'))")
     List<MedicalRecord> searchRecords(@Param("keyword") String keyword);
    List<MedicalRecord> findByPatient_PatientIdAndDoctor_DoctorId(Integer patientId, Integer doctorId);
    
}
