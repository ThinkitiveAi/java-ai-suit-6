package com.healthfirst.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.healthfirst.dto.PatientLoginRequest;
import com.healthfirst.dto.PatientLoginResponse;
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
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PatientController.class)
class PatientLoginControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PatientService patientService;

    @Autowired
    private ObjectMapper objectMapper;

    private PatientLoginRequest validLoginRequest;

    @BeforeEach
    void setUp() {
        validLoginRequest = new PatientLoginRequest();
        validLoginRequest.setEmail("jane.smith@example.com");
        validLoginRequest.setPassword("SecurePass123!");
    }

    @Test
    void loginPatient_Success() throws Exception {
        // Given
        PatientLoginResponse successResponse = createSuccessResponse();
        when(patientService.loginPatient(any(PatientLoginRequest.class)))
                .thenReturn(successResponse);

        // When & Then
        mockMvc.perform(post("/patients/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.data.accessToken").value("jwt-token-here"))
                .andExpect(jsonPath("$.data.expiresIn").value(1800000))
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.patient.email").value("jane.smith@example.com"))
                .andExpect(jsonPath("$.data.patient.firstName").value("Jane"))
                .andExpect(jsonPath("$.data.patient.lastName").value("Smith"))
                .andExpect(jsonPath("$.data.patient.dateOfBirth").value("1990-05-15"))
                .andExpect(jsonPath("$.data.patient.gender").value("FEMALE"))
                .andExpect(jsonPath("$.data.patient.emailVerified").value(false))
                .andExpect(jsonPath("$.data.patient.phoneVerified").value(false))
                .andExpect(jsonPath("$.data.patient.active").value(true))
                .andExpect(jsonPath("$.data.patient.address.street").value("456 Main Street"))
                .andExpect(jsonPath("$.data.patient.address.city").value("Boston"))
                .andExpect(jsonPath("$.data.patient.address.state").value("MA"))
                .andExpect(jsonPath("$.data.patient.address.zip").value("02101"))
                .andExpect(jsonPath("$.data.patient.emergencyContact.name").value("John Smith"))
                .andExpect(jsonPath("$.data.patient.emergencyContact.phone").value("+1234567891"))
                .andExpect(jsonPath("$.data.patient.emergencyContact.relationship").value("spouse"))
                .andExpect(jsonPath("$.data.patient.medicalHistory").isArray())
                .andExpect(jsonPath("$.data.patient.medicalHistory[0]").value("Hypertension"))
                .andExpect(jsonPath("$.data.patient.medicalHistory[1]").value("Diabetes"))
                .andExpect(jsonPath("$.data.patient.insuranceInfo.provider").value("Blue Cross"))
                .andExpect(jsonPath("$.data.patient.insuranceInfo.policyNumber").value("BC123456789"));
    }

    @Test
    void loginPatient_InvalidCredentials() throws Exception {
        // Given
        PatientLoginResponse errorResponse = new PatientLoginResponse(
                false, "Invalid email or password", null, LocalDateTime.now());
        when(patientService.loginPatient(any(PatientLoginRequest.class)))
                .thenReturn(errorResponse);

        // When & Then
        mockMvc.perform(post("/patients/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void loginPatient_ValidationError_MissingEmail() throws Exception {
        // Given
        validLoginRequest.setEmail("");

        // When & Then
        mockMvc.perform(post("/patients/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.email").value("Email is required"));
    }

    @Test
    void loginPatient_ValidationError_InvalidEmail() throws Exception {
        // Given
        validLoginRequest.setEmail("invalid-email");

        // When & Then
        mockMvc.perform(post("/patients/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.email").value("Email must be a valid email address"));
    }

    @Test
    void loginPatient_ValidationError_MissingPassword() throws Exception {
        // Given
        validLoginRequest.setPassword("");

        // When & Then
        mockMvc.perform(post("/patients/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.password").value("Password is required"));
    }

    @Test
    void loginPatient_ValidationError_NullEmail() throws Exception {
        // Given
        validLoginRequest.setEmail(null);

        // When & Then
        mockMvc.perform(post("/patients/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.email").value("Email is required"));
    }

    @Test
    void loginPatient_ValidationError_NullPassword() throws Exception {
        // Given
        validLoginRequest.setPassword(null);

        // When & Then
        mockMvc.perform(post("/patients/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.password").value("Password is required"));
    }

    @Test
    void loginPatient_WithNullOptionalFields() throws Exception {
        // Given
        PatientLoginResponse successResponse = createSuccessResponseWithNullFields();
        when(patientService.loginPatient(any(PatientLoginRequest.class)))
                .thenReturn(successResponse);

        // When & Then
        mockMvc.perform(post("/patients/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.data.patient.email").value("jane.smith@example.com"))
                .andExpect(jsonPath("$.data.patient.emergencyContact").doesNotExist())
                .andExpect(jsonPath("$.data.patient.insuranceInfo").doesNotExist())
                .andExpect(jsonPath("$.data.patient.medicalHistory").doesNotExist());
    }

    private PatientLoginResponse createSuccessResponse() {
        PatientLoginResponse.LoginData loginData = new PatientLoginResponse.LoginData();
        loginData.setAccessToken("jwt-token-here");
        loginData.setExpiresIn(1800000L);
        loginData.setTokenType("Bearer");
        loginData.setPatient(createPatientInfo());

        return new PatientLoginResponse(
                true,
                "Login successful",
                loginData,
                LocalDateTime.now()
        );
    }

    private PatientLoginResponse createSuccessResponseWithNullFields() {
        PatientLoginResponse.LoginData loginData = new PatientLoginResponse.LoginData();
        loginData.setAccessToken("jwt-token-here");
        loginData.setExpiresIn(1800000L);
        loginData.setTokenType("Bearer");
        loginData.setPatient(createPatientInfoWithNullFields());

        return new PatientLoginResponse(
                true,
                "Login successful",
                loginData,
                LocalDateTime.now()
        );
    }

    private PatientLoginResponse.PatientInfo createPatientInfo() {
        PatientLoginResponse.PatientInfo patientInfo = new PatientLoginResponse.PatientInfo();
        patientInfo.setId(UUID.randomUUID().toString());
        patientInfo.setFirstName("Jane");
        patientInfo.setLastName("Smith");
        patientInfo.setEmail("jane.smith@example.com");
        patientInfo.setPhoneNumber("+1234567890");
        patientInfo.setDateOfBirth(LocalDate.of(1990, 5, 15));
        patientInfo.setGender(Patient.Gender.FEMALE);
        patientInfo.setEmailVerified(false);
        patientInfo.setPhoneVerified(false);
        patientInfo.setActive(true);
        patientInfo.setCreatedAt(LocalDateTime.now());

        PatientLoginResponse.AddressInfo addressInfo = new PatientLoginResponse.AddressInfo();
        addressInfo.setStreet("456 Main Street");
        addressInfo.setCity("Boston");
        addressInfo.setState("MA");
        addressInfo.setZip("02101");
        patientInfo.setAddress(addressInfo);

        PatientLoginResponse.EmergencyContactInfo emergencyContactInfo = new PatientLoginResponse.EmergencyContactInfo();
        emergencyContactInfo.setName("John Smith");
        emergencyContactInfo.setPhone("+1234567891");
        emergencyContactInfo.setRelationship("spouse");
        patientInfo.setEmergencyContact(emergencyContactInfo);

        patientInfo.setMedicalHistory(Arrays.asList("Hypertension", "Diabetes"));

        PatientLoginResponse.InsuranceInfo insuranceInfo = new PatientLoginResponse.InsuranceInfo();
        insuranceInfo.setProvider("Blue Cross");
        insuranceInfo.setPolicyNumber("BC123456789");
        patientInfo.setInsuranceInfo(insuranceInfo);

        return patientInfo;
    }

    private PatientLoginResponse.PatientInfo createPatientInfoWithNullFields() {
        PatientLoginResponse.PatientInfo patientInfo = new PatientLoginResponse.PatientInfo();
        patientInfo.setId(UUID.randomUUID().toString());
        patientInfo.setFirstName("Jane");
        patientInfo.setLastName("Smith");
        patientInfo.setEmail("jane.smith@example.com");
        patientInfo.setPhoneNumber("+1234567890");
        patientInfo.setDateOfBirth(LocalDate.of(1990, 5, 15));
        patientInfo.setGender(Patient.Gender.FEMALE);
        patientInfo.setEmailVerified(false);
        patientInfo.setPhoneVerified(false);
        patientInfo.setActive(true);
        patientInfo.setCreatedAt(LocalDateTime.now());

        PatientLoginResponse.AddressInfo addressInfo = new PatientLoginResponse.AddressInfo();
        addressInfo.setStreet("456 Main Street");
        addressInfo.setCity("Boston");
        addressInfo.setState("MA");
        addressInfo.setZip("02101");
        patientInfo.setAddress(addressInfo);

        // Null optional fields
        patientInfo.setEmergencyContact(null);
        patientInfo.setInsuranceInfo(null);
        patientInfo.setMedicalHistory(null);

        return patientInfo;
    }
} 