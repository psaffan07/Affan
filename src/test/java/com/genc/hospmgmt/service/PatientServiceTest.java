package com.genc.hospmgmt.service;



import com.genc.hospmgmt.entity.Patient;
import com.genc.hospmgmt.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
 
import java.util.*;
 
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
 
class PatientServiceTest {
 
    @Mock
    private PatientRepository patientRepository;
 
    @Mock
    private PasswordEncoder passwordEncoder;
 
    @InjectMocks
    private PatientService patientService;
 
    private Patient patient;
 
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        patient = new Patient();
        patient.setPatientId(1);
        patient.setName("Affan");
        patient.setEmail("john@example.com");
        patient.setPassword("plainPassword");
    }
 
    @Test
    void testRegisterPatient_ShouldEncodePasswordAndSave() {
        when(passwordEncoder.encode("plainPassword")).thenReturn("encodedPassword");
        when(patientRepository.save(any(Patient.class))).thenReturn(patient);
 
        Patient saved = patientService.registerPatient(patient);
 
        assertEquals("encodedPassword", saved.getPassword());
        verify(patientRepository, times(1)).save(patient);
    }
 
    @Test
    void testGetAllPatients_ShouldReturnList() {
        when(patientRepository.findAll()).thenReturn(List.of(patient));
 
        List<Patient> result = patientService.getAllPatients();
 
        assertEquals(1, result.size());
        assertEquals("Affan", result.get(0).getName());
    }
 
    @Test
    void testGetPatientDetails_ShouldReturnPatient() {
        when(patientRepository.findById(1)).thenReturn(Optional.of(patient));
 
        Patient result = patientService.getPatientDetails(1);
 
        assertNotNull(result);
        assertEquals("Affan", result.getName());
    }
 
   
 
    @Test
    void testDeletePatient_ShouldDeleteIfExists() {
        when(patientRepository.existsById(1)).thenReturn(true);
 
        patientService.deletePatient(1);
 
        verify(patientRepository, times(1)).deleteById(1);
    }
 
    @Test
    void testDeletePatient_ShouldThrowIfNotExists() {
        when(patientRepository.existsById(1)).thenReturn(false);
 
        assertThrows(RuntimeException.class, () -> patientService.deletePatient(1));
    }
 
    @Test
    void testSavePatient_CreateNew() {
        patient.setPatientId(null);
        when(patientRepository.save(patient)).thenReturn(patient);
 
        patientService.savePatient(patient);
 
        verify(patientRepository, times(1)).save(patient);
    }
 
    @Test
    void testSavePatient_UpdateExisting() {
        when(patientRepository.findById(1)).thenReturn(Optional.of(patient));
        when(patientRepository.save(patient)).thenReturn(patient);
 
        patientService.savePatient(patient);
 
        verify(patientRepository, times(1)).save(patient);
    }
 
    @Test
    void testCountPatients_ShouldReturnCount() {
        when(patientRepository.count()).thenReturn(5L);
 
        long count = patientService.countPatients();
 
        assertEquals(5L, count);
    }
 
    @Test
    void testAddService_ShouldEncodePasswordAndSave() {
        when(passwordEncoder.encode("plainPassword")).thenReturn("encodedPassword");
        when(patientRepository.save(patient)).thenReturn(patient);
 
        Patient result = patientService.addService(patient);
 
        assertEquals("encodedPassword", result.getPassword());
        verify(patientRepository, times(1)).save(patient);
    }
 
    @Test
    void testFindByEmail_ShouldReturnOptional() {
        when(patientRepository.findByEmail("john@example.com")).thenReturn(Optional.of(patient));
 
        Optional<Patient> result = patientService.findByEmail("john@example.com");
 
        assertTrue(result.isPresent());
        assertEquals("Affan", result.get().getName());
    }
 
    @Test
    void testGetAllPatientsWithPageable_ShouldReturnPage() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Patient> page = new PageImpl<>(List.of(patient));
 
        when(patientRepository.findAll(pageable)).thenReturn(page);
 
        Page<Patient> result = patientService.getAllPatients(pageable);
 
        assertEquals(1, result.getTotalElements());
        assertEquals("Affan", result.getContent().get(0).getName());
    }
}
