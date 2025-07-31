package com.healthfirst.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.healthfirst.dto.ProviderLoginRequest;
import com.healthfirst.dto.ProviderLoginResponse;
import com.healthfirst.service.ProviderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProviderController.class)
class ProviderLoginControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProviderService providerService;

    @Autowired
    private ObjectMapper objectMapper;

    private ProviderLoginRequest validLoginRequest;

    @BeforeEach
    void setUp() {
        validLoginRequest = new ProviderLoginRequest();
        validLoginRequest.setEmail("john.doe@example.com");
        validLoginRequest.setPassword("SecurePass123!");
    }

    @Test
    void loginProvider_Success() throws Exception {
        // Given
        ProviderLoginResponse successResponse = createSuccessResponse();
        when(providerService.loginProvider(any(ProviderLoginRequest.class)))
                .thenReturn(successResponse);

        // When & Then
        mockMvc.perform(post("/providers/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.data.accessToken").value("jwt-token-here"))
                .andExpect(jsonPath("$.data.expiresIn").value(3600000))
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.provider.email").value("john.doe@example.com"))
                .andExpect(jsonPath("$.data.provider.firstName").value("John"))
                .andExpect(jsonPath("$.data.provider.lastName").value("Doe"))
                .andExpect(jsonPath("$.data.provider.specialization").value("Cardiology"))
                .andExpect(jsonPath("$.data.provider.licenseNumber").value("LIC123456"))
                .andExpect(jsonPath("$.data.provider.yearsOfExperience").value(10))
                .andExpect(jsonPath("$.data.provider.verificationStatus").value("PENDING"))
                .andExpect(jsonPath("$.data.provider.active").value(true))
                .andExpect(jsonPath("$.data.provider.clinicAddress.street").value("123 Medical Center Dr"))
                .andExpect(jsonPath("$.data.provider.clinicAddress.city").value("New York"))
                .andExpect(jsonPath("$.data.provider.clinicAddress.state").value("NY"))
                .andExpect(jsonPath("$.data.provider.clinicAddress.zip").value("10001"));
    }

    @Test
    void loginProvider_InvalidCredentials() throws Exception {
        // Given
        ProviderLoginResponse errorResponse = new ProviderLoginResponse(
                false, "Invalid email or password", null, LocalDateTime.now());
        when(providerService.loginProvider(any(ProviderLoginRequest.class)))
                .thenReturn(errorResponse);

        // When & Then
        mockMvc.perform(post("/providers/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void loginProvider_ValidationError_MissingEmail() throws Exception {
        // Given
        validLoginRequest.setEmail("");

        // When & Then
        mockMvc.perform(post("/providers/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.email").value("Email is required"));
    }

    @Test
    void loginProvider_ValidationError_InvalidEmail() throws Exception {
        // Given
        validLoginRequest.setEmail("invalid-email");

        // When & Then
        mockMvc.perform(post("/providers/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.email").value("Email must be a valid email address"));
    }

    @Test
    void loginProvider_ValidationError_MissingPassword() throws Exception {
        // Given
        validLoginRequest.setPassword("");

        // When & Then
        mockMvc.perform(post("/providers/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.password").value("Password is required"));
    }

    @Test
    void loginProvider_ValidationError_NullEmail() throws Exception {
        // Given
        validLoginRequest.setEmail(null);

        // When & Then
        mockMvc.perform(post("/providers/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.email").value("Email is required"));
    }

    @Test
    void loginProvider_ValidationError_NullPassword() throws Exception {
        // Given
        validLoginRequest.setPassword(null);

        // When & Then
        mockMvc.perform(post("/providers/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.password").value("Password is required"));
    }

    private ProviderLoginResponse createSuccessResponse() {
        ProviderLoginResponse.LoginData loginData = new ProviderLoginResponse.LoginData();
        loginData.setAccessToken("jwt-token-here");
        loginData.setExpiresIn(3600000L);
        loginData.setTokenType("Bearer");
        loginData.setProvider(createProviderInfo());

        return new ProviderLoginResponse(
                true,
                "Login successful",
                loginData,
                LocalDateTime.now()
        );
    }

    private ProviderLoginResponse.ProviderInfo createProviderInfo() {
        ProviderLoginResponse.ProviderInfo providerInfo = new ProviderLoginResponse.ProviderInfo();
        providerInfo.setId(UUID.randomUUID().toString());
        providerInfo.setFirstName("John");
        providerInfo.setLastName("Doe");
        providerInfo.setEmail("john.doe@example.com");
        providerInfo.setPhoneNumber("+1234567890");
        providerInfo.setSpecialization("Cardiology");
        providerInfo.setLicenseNumber("LIC123456");
        providerInfo.setYearsOfExperience(10);
        providerInfo.setVerificationStatus(com.healthfirst.entity.Provider.VerificationStatus.PENDING);
        providerInfo.setActive(true);
        providerInfo.setCreatedAt(LocalDateTime.now());

        ProviderLoginResponse.ClinicAddressInfo clinicAddressInfo = new ProviderLoginResponse.ClinicAddressInfo();
        clinicAddressInfo.setStreet("123 Medical Center Dr");
        clinicAddressInfo.setCity("New York");
        clinicAddressInfo.setState("NY");
        clinicAddressInfo.setZip("10001");
        providerInfo.setClinicAddress(clinicAddressInfo);

        return providerInfo;
    }
} 