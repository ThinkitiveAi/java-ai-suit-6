package com.healthfirst.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.healthfirst.dto.PatientRegistrationRequest;
import com.healthfirst.dto.PatientRegistrationResponse;
import com.healthfirst.entity.Patient;
import com.healthfirst.service.PatientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PatientController.class)
class PatientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PatientService patientService;

    @Autowired
    private ObjectMapper objectMapper;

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
    void registerPatient_Success() throws Exception {
        // Given
        PatientRegistrationResponse successResponse = createSuccessResponse();
        when(patientService.registerPatient(any(PatientRegistrationRequest.class)))
                .thenReturn(successResponse);

        // When & Then
        mockMvc.perform(post("/patients/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Patient registered successfully. Verification email sent."))
                .andExpect(jsonPath("$.data.patientId").value("uuid-here"))
                .andExpect(jsonPath("$.data.email").value("jane.smith@example.com"))
                .andExpect(jsonPath("$.data.phoneNumber").value("+1234567890"))
                .andExpect(jsonPath("$.data.emailVerified").value(false))
                .andExpect(jsonPath("$.data.phoneVerified").value(false));
    }

    @Test
    void registerPatient_DuplicateEmail() throws Exception {
        // Given
        PatientRegistrationResponse errorResponse = new PatientRegistrationResponse(
                false, "Email address is already registered", null, java.time.LocalDateTime.now());
        when(patientService.registerPatient(any(PatientRegistrationRequest.class)))
                .thenReturn(errorResponse);

        // When & Then
        mockMvc.perform(post("/patients/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Email address is already registered"));
    }

    @Test
    void registerPatient_ValidationError_MissingFirstName() throws Exception {
        // Given
        validRequest.setFirstName("");

        // When & Then
        mockMvc.perform(post("/patients/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.firstName").value("First name is required"));
    }

    @Test
    void registerPatient_ValidationError_InvalidEmail() throws Exception {
        // Given
        validRequest.setEmail("invalid-email");

        // When & Then
        mockMvc.perform(post("/patients/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.email").value("Email must be a valid email address"));
    }

    @Test
    void registerPatient_ValidationError_InvalidPhoneNumber() throws Exception {
        // Given
        validRequest.setPhoneNumber("1234567890"); // Missing + prefix

        // When & Then
        mockMvc.perform(post("/patients/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.phoneNumber").value("Phone number must be in international format (e.g., +1234567890)"));
    }

    @Test
    void registerPatient_ValidationError_WeakPassword() throws Exception {
        // Given
        validRequest.setPassword("weak"); // Too short and missing required characters
        validRequest.setConfirmPassword("weak");

        // When & Then
        mockMvc.perform(post("/patients/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.password").value("Password must be at least 8 characters long and contain at least one uppercase letter, one lowercase letter, one number, and one special character"));
    }

    @Test
    void registerPatient_ValidationError_PasswordMismatch() throws Exception {
        // Given
        validRequest.setConfirmPassword("DifferentPassword123!");

        // When & Then
        mockMvc.perform(post("/patients/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.isPasswordMatching").value("Password and confirmation password must match"));
    }

    @Test
    void registerPatient_ValidationError_InvalidDateOfBirth() throws Exception {
        // Given
        validRequest.setDateOfBirth(LocalDate.now().plusDays(1)); // Future date

        // When & Then
        mockMvc.perform(post("/patients/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.dateOfBirth").value("Date of birth must be in the past"));
    }

    @Test
    void registerPatient_ValidationError_UnderAge() throws Exception {
        // Given
        validRequest.setDateOfBirth(LocalDate.now().minusYears(10)); // 10 years old

        // When & Then
        mockMvc.perform(post("/patients/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.isAgeCompliant").value("Patient must be at least 13 years old"));
    }

    @Test
    void registerPatient_ValidationError_InvalidGender() throws Exception {
        // Given
        validRequest.setGender(null);

        // When & Then
        mockMvc.perform(post("/patients/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.gender").value("Gender is required"));
    }

    @Test
    void registerPatient_ValidationError_InvalidAddress() throws Exception {
        // Given
        validRequest.getAddress().setZip("invalid");

        // When & Then
        mockMvc.perform(post("/patients/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.address.zip").value("ZIP code must be in valid format (e.g., 12345 or 12345-6789)"));
    }

    @Test
    void registerPatient_ValidationError_InvalidEmergencyContact() throws Exception {
        // Given
        validRequest.getEmergencyContact().setPhone("invalid-phone");

        // When & Then
        mockMvc.perform(post("/patients/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.emergencyContact.phone").value("Emergency contact phone must be in international format"));
    }

    @Test
    void registerPatient_WithoutOptionalFields() throws Exception {
        // Given
        validRequest.setEmergencyContact(null);
        validRequest.setInsuranceInfo(null);
        validRequest.setMedicalHistory(null);

        PatientRegistrationResponse successResponse = createSuccessResponse();
        when(patientService.registerPatient(any(PatientRegistrationRequest.class)))
                .thenReturn(successResponse);

        // When & Then
        mockMvc.perform(post("/patients/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Patient registered successfully. Verification email sent."));
    }

    private PatientRegistrationResponse createSuccessResponse() {
        PatientRegistrationResponse.PatientData patientData = new PatientRegistrationResponse.PatientData();
        patientData.setPatientId("uuid-here");
        patientData.setEmail("jane.smith@example.com");
        patientData.setPhoneNumber("+1234567890");
        patientData.setEmailVerified(false);
        patientData.setPhoneVerified(false);

        return new PatientRegistrationResponse(
                true,
                "Patient registered successfully. Verification email sent.",
                patientData,
                java.time.LocalDateTime.now()
        );
    }
} 