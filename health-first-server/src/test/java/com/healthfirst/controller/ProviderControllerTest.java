package com.healthfirst.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.healthfirst.dto.ProviderRegistrationRequest;
import com.healthfirst.dto.ProviderRegistrationResponse;
import com.healthfirst.service.ProviderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProviderController.class)
class ProviderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProviderService providerService;

    @Autowired
    private ObjectMapper objectMapper;

    private ProviderRegistrationRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new ProviderRegistrationRequest();
        validRequest.setFirstName("John");
        validRequest.setLastName("Doe");
        validRequest.setEmail("john.doe@example.com");
        validRequest.setPhoneNumber("+1234567890");
        validRequest.setPassword("SecurePass123!");
        validRequest.setSpecialization("Cardiology");
        validRequest.setLicenseNumber("LIC123456");
        validRequest.setYearsOfExperience(10);

        ProviderRegistrationRequest.ClinicAddressDto clinicAddress = new ProviderRegistrationRequest.ClinicAddressDto();
        clinicAddress.setStreet("123 Medical Center Dr");
        clinicAddress.setCity("New York");
        clinicAddress.setState("NY");
        clinicAddress.setZip("10001");
        validRequest.setClinicAddress(clinicAddress);
    }

    @Test
    void registerProvider_Success() throws Exception {
        // Given
        ProviderRegistrationResponse successResponse = createSuccessResponse();
        when(providerService.registerProvider(any(ProviderRegistrationRequest.class)))
                .thenReturn(successResponse);

        // When & Then
        mockMvc.perform(post("/providers/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Provider registered successfully. Verification pending."))
                .andExpect(jsonPath("$.provider.email").value("john.doe@example.com"))
                .andExpect(jsonPath("$.provider.firstName").value("John"))
                .andExpect(jsonPath("$.provider.lastName").value("Doe"))
                .andExpect(jsonPath("$.provider.specialization").value("Cardiology"))
                .andExpect(jsonPath("$.provider.licenseNumber").value("LIC123456"))
                .andExpect(jsonPath("$.provider.yearsOfExperience").value(10))
                .andExpect(jsonPath("$.provider.verificationStatus").value("PENDING"))
                .andExpect(jsonPath("$.provider.active").value(true))
                .andExpect(jsonPath("$.provider.clinicAddress.street").value("123 Medical Center Dr"))
                .andExpect(jsonPath("$.provider.clinicAddress.city").value("New York"))
                .andExpect(jsonPath("$.provider.clinicAddress.state").value("NY"))
                .andExpect(jsonPath("$.provider.clinicAddress.zip").value("10001"));
    }

    @Test
    void registerProvider_DuplicateEmail() throws Exception {
        // Given
        ProviderRegistrationResponse errorResponse = new ProviderRegistrationResponse(
                false, "Email address is already registered", null, java.time.LocalDateTime.now());
        when(providerService.registerProvider(any(ProviderRegistrationRequest.class)))
                .thenReturn(errorResponse);

        // When & Then
        mockMvc.perform(post("/providers/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Email address is already registered"));
    }

    @Test
    void registerProvider_ValidationError_MissingFirstName() throws Exception {
        // Given
        validRequest.setFirstName("");

        // When & Then
        mockMvc.perform(post("/providers/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.firstName").value("First name is required"));
    }

    @Test
    void registerProvider_ValidationError_InvalidEmail() throws Exception {
        // Given
        validRequest.setEmail("invalid-email");

        // When & Then
        mockMvc.perform(post("/providers/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.email").value("Email must be a valid email address"));
    }

    @Test
    void registerProvider_ValidationError_InvalidPhoneNumber() throws Exception {
        // Given
        validRequest.setPhoneNumber("1234567890"); // Missing + prefix

        // When & Then
        mockMvc.perform(post("/providers/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.phoneNumber").value("Phone number must be in international format (e.g., +1234567890)"));
    }

    @Test
    void registerProvider_ValidationError_WeakPassword() throws Exception {
        // Given
        validRequest.setPassword("weak"); // Too short and missing required characters

        // When & Then
        mockMvc.perform(post("/providers/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.password").value("Password must be at least 8 characters long and contain at least one uppercase letter, one lowercase letter, one number, and one special character"));
    }

    @Test
    void registerProvider_ValidationError_InvalidLicenseNumber() throws Exception {
        // Given
        validRequest.setLicenseNumber("LIC-123-456"); // Contains special characters

        // When & Then
        mockMvc.perform(post("/providers/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.licenseNumber").value("License number must be alphanumeric"));
    }

    @Test
    void registerProvider_ValidationError_InvalidZipCode() throws Exception {
        // Given
        validRequest.getClinicAddress().setZip("invalid");

        // When & Then
        mockMvc.perform(post("/providers/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.clinicAddress.zip").value("ZIP code must be in valid format (e.g., 12345 or 12345-6789)"));
    }

    private ProviderRegistrationResponse createSuccessResponse() {
        ProviderRegistrationResponse.ProviderInfo providerInfo = new ProviderRegistrationResponse.ProviderInfo();
        providerInfo.setId(java.util.UUID.randomUUID());
        providerInfo.setFirstName("John");
        providerInfo.setLastName("Doe");
        providerInfo.setEmail("john.doe@example.com");
        providerInfo.setPhoneNumber("+1234567890");
        providerInfo.setSpecialization("Cardiology");
        providerInfo.setLicenseNumber("LIC123456");
        providerInfo.setYearsOfExperience(10);
        providerInfo.setVerificationStatus(com.healthfirst.entity.Provider.VerificationStatus.PENDING);
        providerInfo.setActive(true);
        providerInfo.setCreatedAt(java.time.LocalDateTime.now());

        ProviderRegistrationResponse.ClinicAddressInfo clinicAddressInfo = new ProviderRegistrationResponse.ClinicAddressInfo();
        clinicAddressInfo.setStreet("123 Medical Center Dr");
        clinicAddressInfo.setCity("New York");
        clinicAddressInfo.setState("NY");
        clinicAddressInfo.setZip("10001");
        providerInfo.setClinicAddress(clinicAddressInfo);

        return new ProviderRegistrationResponse(
                true,
                "Provider registered successfully. Verification pending.",
                providerInfo,
                java.time.LocalDateTime.now()
        );
    }
} 