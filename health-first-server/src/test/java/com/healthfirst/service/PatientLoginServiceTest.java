package com.healthfirst.service;

import com.healthfirst.dto.PatientLoginRequest;
import com.healthfirst.dto.PatientLoginResponse;
import com.healthfirst.entity.Patient;
import com.healthfirst.repository.PatientRepository;
import com.healthfirst.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientLoginServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private PatientService patientService;

    private PatientLoginRequest validLoginRequest;
    private Patient mockPatient;

    @BeforeEach
    void setUp() {
        validLoginRequest = new PatientLoginRequest();
        validLoginRequest.setEmail("jane.smith@example.com");
        validLoginRequest.setPassword("SecurePass123!");

        mockPatient = createMockPatient();
    }

    @Test
    void loginPatient_Success() {
        // Given
        when(patientRepository.findByEmail("jane.smith@example.com")).thenReturn(Optional.of(mockPatient));
        when(passwordEncoder.matches("SecurePass123!", "hashedPassword")).thenReturn(true);
        when(jwtUtil.generatePatientToken(anyString(), anyString(), anyString()))
                .thenReturn("jwt-token-here");
        when(jwtUtil.getPatientExpirationTime()).thenReturn(1800000L);

        // When
        PatientLoginResponse response = patientService.loginPatient(validLoginRequest);

        // Then
        assertTrue(response.isSuccess());
        assertEquals("Login successful", response.getMessage());
        assertNotNull(response.getData());
        assertEquals("jwt-token-here", response.getData().getAccessToken());
        assertEquals(1800000L, response.getData().getExpiresIn());
        assertEquals("Bearer", response.getData().getTokenType());
        
        // Verify patient info
        assertNotNull(response.getData().getPatient());
        assertEquals("jane.smith@example.com", response.getData().getPatient().getEmail());
        assertEquals("Jane", response.getData().getPatient().getFirstName());
        assertEquals("Smith", response.getData().getPatient().getLastName());
        assertEquals(LocalDate.of(1990, 5, 15), response.getData().getPatient().getDateOfBirth());
        assertEquals(Patient.Gender.FEMALE, response.getData().getPatient().getGender());
        assertFalse(response.getData().getPatient().isEmailVerified());
        assertFalse(response.getData().getPatient().isPhoneVerified());
        assertTrue(response.getData().getPatient().isActive());

        // Verify address
        assertNotNull(response.getData().getPatient().getAddress());
        assertEquals("456 Main Street", response.getData().getPatient().getAddress().getStreet());
        assertEquals("Boston", response.getData().getPatient().getAddress().getCity());
        assertEquals("MA", response.getData().getPatient().getAddress().getState());
        assertEquals("02101", response.getData().getPatient().getAddress().getZip());

        // Verify emergency contact
        assertNotNull(response.getData().getPatient().getEmergencyContact());
        assertEquals("John Smith", response.getData().getPatient().getEmergencyContact().getName());
        assertEquals("+1234567891", response.getData().getPatient().getEmergencyContact().getPhone());
        assertEquals("spouse", response.getData().getPatient().getEmergencyContact().getRelationship());

        // Verify medical history
        assertNotNull(response.getData().getPatient().getMedicalHistory());
        assertEquals(Arrays.asList("Hypertension", "Diabetes"), response.getData().getPatient().getMedicalHistory());

        // Verify insurance info
        assertNotNull(response.getData().getPatient().getInsuranceInfo());
        assertEquals("Blue Cross", response.getData().getPatient().getInsuranceInfo().getProvider());
        assertEquals("BC123456789", response.getData().getPatient().getInsuranceInfo().getPolicyNumber());

        verify(patientRepository).findByEmail("jane.smith@example.com");
        verify(passwordEncoder).matches("SecurePass123!", "hashedPassword");
        verify(jwtUtil).generatePatientToken(mockPatient.getId().toString(), "jane.smith@example.com", "PATIENT");
        verify(jwtUtil).getPatientExpirationTime();
    }

    @Test
    void loginPatient_PatientNotFound() {
        // Given
        when(patientRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        // When
        PatientLoginResponse response = patientService.loginPatient(validLoginRequest);

        // Then
        assertFalse(response.isSuccess());
        assertEquals("Invalid email or password", response.getMessage());
        assertNull(response.getData());

        verify(patientRepository).findByEmail("jane.smith@example.com");
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtUtil, never()).generatePatientToken(anyString(), anyString(), anyString());
    }

    @Test
    void loginPatient_InvalidPassword() {
        // Given
        when(patientRepository.findByEmail("jane.smith@example.com")).thenReturn(Optional.of(mockPatient));
        when(passwordEncoder.matches("WrongPassword123!", "hashedPassword")).thenReturn(false);

        // When
        validLoginRequest.setPassword("WrongPassword123!");
        PatientLoginResponse response = patientService.loginPatient(validLoginRequest);

        // Then
        assertFalse(response.isSuccess());
        assertEquals("Invalid email or password", response.getMessage());
        assertNull(response.getData());

        verify(patientRepository).findByEmail("jane.smith@example.com");
        verify(passwordEncoder).matches("WrongPassword123!", "hashedPassword");
        verify(jwtUtil, never()).generatePatientToken(anyString(), anyString(), anyString());
    }

    @Test
    void loginPatient_InactiveAccount() {
        // Given
        mockPatient.setIsActive(false);
        when(patientRepository.findByEmail("jane.smith@example.com")).thenReturn(Optional.of(mockPatient));

        // When
        PatientLoginResponse response = patientService.loginPatient(validLoginRequest);

        // Then
        assertFalse(response.isSuccess());
        assertEquals("Account is deactivated. Please contact support.", response.getMessage());
        assertNull(response.getData());

        verify(patientRepository).findByEmail("jane.smith@example.com");
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtUtil, never()).generatePatientToken(anyString(), anyString(), anyString());
    }

    @Test
    void loginPatient_EmptyEmail() {
        // Given
        validLoginRequest.setEmail("");

        // When
        PatientLoginResponse response = patientService.loginPatient(validLoginRequest);

        // Then
        assertFalse(response.isSuccess());
        assertEquals("Invalid email or password", response.getMessage());
        assertNull(response.getData());

        verify(patientRepository).findByEmail("");
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtUtil, never()).generatePatientToken(anyString(), anyString(), anyString());
    }

    @Test
    void loginPatient_EmptyPassword() {
        // Given
        validLoginRequest.setPassword("");

        // When
        PatientLoginResponse response = patientService.loginPatient(validLoginRequest);

        // Then
        assertFalse(response.isSuccess());
        assertEquals("Invalid email or password", response.getMessage());
        assertNull(response.getData());

        verify(patientRepository).findByEmail("jane.smith@example.com");
        verify(passwordEncoder).matches("", "hashedPassword");
        verify(jwtUtil, never()).generatePatientToken(anyString(), anyString(), anyString());
    }

    @Test
    void loginPatient_WithNullOptionalFields() {
        // Given
        mockPatient.setEmergencyContact(null);
        mockPatient.setInsuranceInfo(null);
        mockPatient.setMedicalHistory(null);

        when(patientRepository.findByEmail("jane.smith@example.com")).thenReturn(Optional.of(mockPatient));
        when(passwordEncoder.matches("SecurePass123!", "hashedPassword")).thenReturn(true);
        when(jwtUtil.generatePatientToken(anyString(), anyString(), anyString()))
                .thenReturn("jwt-token-here");
        when(jwtUtil.getPatientExpirationTime()).thenReturn(1800000L);

        // When
        PatientLoginResponse response = patientService.loginPatient(validLoginRequest);

        // Then
        assertTrue(response.isSuccess());
        assertEquals("Login successful", response.getMessage());
        assertNotNull(response.getData().getPatient());
        assertNull(response.getData().getPatient().getEmergencyContact());
        assertNull(response.getData().getPatient().getInsuranceInfo());
        assertNull(response.getData().getPatient().getMedicalHistory());

        verify(patientRepository).findByEmail("jane.smith@example.com");
        verify(passwordEncoder).matches("SecurePass123!", "hashedPassword");
        verify(jwtUtil).generatePatientToken(mockPatient.getId().toString(), "jane.smith@example.com", "PATIENT");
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
        patient.setCreatedAt(LocalDateTime.now());
        patient.setUpdatedAt(LocalDateTime.now());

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