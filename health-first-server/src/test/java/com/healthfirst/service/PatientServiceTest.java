package com.healthfirst.service;

import com.healthfirst.dto.PatientRegistrationRequest;
import com.healthfirst.dto.PatientRegistrationResponse;
import com.healthfirst.entity.Patient;
import com.healthfirst.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PatientService patientService;

    private PatientRegistrationRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new PatientRegistrationRequest();
        validRequest.setFirstName("Jane");
        validRequest.setLastName("Smith");
        validRequest.setEmail("jane.smith@example.com");
        validRequest.setPhoneNumber("+1234567890");
        validRequest.setPassword("SecurePass123!");
        validRequest.setConfirmPassword("SecurePass123!");
        validRequest.setDateOfBirth(LocalDate.of(1990, 5, 15));
        validRequest.setGender(Patient.Gender.FEMALE);

        PatientRegistrationRequest.AddressDto address = new PatientRegistrationRequest.AddressDto();
        address.setStreet("456 Main Street");
        address.setCity("Boston");
        address.setState("MA");
        address.setZip("02101");
        validRequest.setAddress(address);

        PatientRegistrationRequest.EmergencyContactDto emergencyContact = new PatientRegistrationRequest.EmergencyContactDto();
        emergencyContact.setName("John Smith");
        emergencyContact.setPhone("+1234567891");
        emergencyContact.setRelationship("spouse");
        validRequest.setEmergencyContact(emergencyContact);

        PatientRegistrationRequest.InsuranceInfoDto insuranceInfo = new PatientRegistrationRequest.InsuranceInfoDto();
        insuranceInfo.setProvider("Blue Cross");
        insuranceInfo.setPolicyNumber("BC123456789");
        validRequest.setInsuranceInfo(insuranceInfo);

        validRequest.setMedicalHistory(Arrays.asList("Hypertension", "Diabetes"));
    }

    @Test
    void registerPatient_Success() {
        // Given
        when(patientRepository.existsByEmail(anyString())).thenReturn(false);
        when(patientRepository.existsByPhoneNumber(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        
        Patient savedPatient = createMockPatient();
        when(patientRepository.save(any(Patient.class))).thenReturn(savedPatient);

        // When
        PatientRegistrationResponse response = patientService.registerPatient(validRequest);

        // Then
        assertTrue(response.isSuccess());
        assertEquals("Patient registered successfully. Verification email sent.", response.getMessage());
        assertNotNull(response.getData());
        assertEquals("jane.smith@example.com", response.getData().getEmail());
        assertEquals("+1234567890", response.getData().getPhoneNumber());
        assertFalse(response.getData().isEmailVerified());
        assertFalse(response.getData().isPhoneVerified());

        verify(patientRepository).existsByEmail("jane.smith@example.com");
        verify(patientRepository).existsByPhoneNumber("+1234567890");
        verify(passwordEncoder).encode("SecurePass123!");
        verify(patientRepository).save(any(Patient.class));
    }

    @Test
    void registerPatient_DuplicateEmail() {
        // Given
        when(patientRepository.existsByEmail(anyString())).thenReturn(true);

        // When
        PatientRegistrationResponse response = patientService.registerPatient(validRequest);

        // Then
        assertFalse(response.isSuccess());
        assertEquals("Email address is already registered", response.getMessage());
        assertNull(response.getData());

        verify(patientRepository).existsByEmail("jane.smith@example.com");
        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    void registerPatient_DuplicatePhoneNumber() {
        // Given
        when(patientRepository.existsByEmail(anyString())).thenReturn(false);
        when(patientRepository.existsByPhoneNumber(anyString())).thenReturn(true);

        // When
        PatientRegistrationResponse response = patientService.registerPatient(validRequest);

        // Then
        assertFalse(response.isSuccess());
        assertEquals("Phone number is already registered", response.getMessage());
        assertNull(response.getData());

        verify(patientRepository).existsByEmail("jane.smith@example.com");
        verify(patientRepository).existsByPhoneNumber("+1234567890");
        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    void registerPatient_WithoutOptionalFields() {
        // Given
        validRequest.setEmergencyContact(null);
        validRequest.setInsuranceInfo(null);
        validRequest.setMedicalHistory(null);

        when(patientRepository.existsByEmail(anyString())).thenReturn(false);
        when(patientRepository.existsByPhoneNumber(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        
        Patient savedPatient = createMockPatient();
        when(patientRepository.save(any(Patient.class))).thenReturn(savedPatient);

        // When
        PatientRegistrationResponse response = patientService.registerPatient(validRequest);

        // Then
        assertTrue(response.isSuccess());
        assertEquals("Patient registered successfully. Verification email sent.", response.getMessage());
        assertNotNull(response.getData());

        verify(patientRepository).save(any(Patient.class));
    }

    @Test
    void registerPatient_WithMedicalHistory() {
        // Given
        validRequest.setMedicalHistory(Arrays.asList("Hypertension", "Diabetes", "Asthma"));

        when(patientRepository.existsByEmail(anyString())).thenReturn(false);
        when(patientRepository.existsByPhoneNumber(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        
        Patient savedPatient = createMockPatient();
        when(patientRepository.save(any(Patient.class))).thenReturn(savedPatient);

        // When
        PatientRegistrationResponse response = patientService.registerPatient(validRequest);

        // Then
        assertTrue(response.isSuccess());
        assertEquals("Patient registered successfully. Verification email sent.", response.getMessage());

        verify(patientRepository).save(any(Patient.class));
    }

    @Test
    void findByEmail_Exists() {
        // Given
        Patient patient = createMockPatient();
        when(patientRepository.findByEmail("jane.smith@example.com")).thenReturn(Optional.of(patient));

        // When
        Optional<Patient> result = patientService.findByEmail("jane.smith@example.com");

        // Then
        assertTrue(result.isPresent());
        assertEquals("jane.smith@example.com", result.get().getEmail());
        verify(patientRepository).findByEmail("jane.smith@example.com");
    }

    @Test
    void findByEmail_NotExists() {
        // Given
        when(patientRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        // When
        Optional<Patient> result = patientService.findByEmail("nonexistent@example.com");

        // Then
        assertFalse(result.isPresent());
        verify(patientRepository).findByEmail("nonexistent@example.com");
    }

    @Test
    void existsByEmail_True() {
        // Given
        when(patientRepository.existsByEmail("jane.smith@example.com")).thenReturn(true);

        // When
        boolean exists = patientService.existsByEmail("jane.smith@example.com");

        // Then
        assertTrue(exists);
        verify(patientRepository).existsByEmail("jane.smith@example.com");
    }

    @Test
    void existsByEmail_False() {
        // Given
        when(patientRepository.existsByEmail("jane.smith@example.com")).thenReturn(false);

        // When
        boolean exists = patientService.existsByEmail("jane.smith@example.com");

        // Then
        assertFalse(exists);
        verify(patientRepository).existsByEmail("jane.smith@example.com");
    }

    private Patient createMockPatient() {
        Patient patient = new Patient();
        patient.setId(UUID.randomUUID());
        patient.setFirstName("Jane");
        patient.setLastName("Smith");
        patient.setEmail("jane.smith@example.com");
        patient.setPhoneNumber("+1234567890");
        patient.setPasswordHash("hashedPassword");
        patient.setDateOfBirth(LocalDate.of(1990, 5, 15));
        patient.setGender(Patient.Gender.FEMALE);
        patient.setEmailVerified(false);
        patient.setPhoneVerified(false);
        patient.setIsActive(true);
        patient.setCreatedAt(java.time.LocalDateTime.now());
        patient.setUpdatedAt(java.time.LocalDateTime.now());

        Patient.Address address = new Patient.Address();
        address.setStreet("456 Main Street");
        address.setCity("Boston");
        address.setState("MA");
        address.setZip("02101");
        patient.setAddress(address);

        Patient.EmergencyContact emergencyContact = new Patient.EmergencyContact();
        emergencyContact.setName("John Smith");
        emergencyContact.setPhone("+1234567891");
        emergencyContact.setRelationship("spouse");
        patient.setEmergencyContact(emergencyContact);

        Patient.InsuranceInfo insuranceInfo = new Patient.InsuranceInfo();
        insuranceInfo.setProvider("Blue Cross");
        insuranceInfo.setPolicyNumber("BC123456789");
        patient.setInsuranceInfo(insuranceInfo);

        patient.setMedicalHistory(Arrays.asList("Hypertension", "Diabetes"));

        return patient;
    }
} 