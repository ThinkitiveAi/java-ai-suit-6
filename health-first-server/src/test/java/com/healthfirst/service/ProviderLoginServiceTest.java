package com.healthfirst.service;

import com.healthfirst.dto.ProviderLoginRequest;
import com.healthfirst.dto.ProviderLoginResponse;
import com.healthfirst.entity.Provider;
import com.healthfirst.repository.ProviderRepository;
import com.healthfirst.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProviderLoginServiceTest {

    @Mock
    private ProviderRepository providerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private ProviderService providerService;

    private ProviderLoginRequest validLoginRequest;
    private Provider mockProvider;

    @BeforeEach
    void setUp() {
        validLoginRequest = new ProviderLoginRequest();
        validLoginRequest.setEmail("john.doe@example.com");
        validLoginRequest.setPassword("SecurePass123!");

        mockProvider = createMockProvider();
    }

    @Test
    void loginProvider_Success() {
        // Given
        when(providerRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(mockProvider));
        when(passwordEncoder.matches("SecurePass123!", "hashedPassword")).thenReturn(true);
        when(jwtUtil.generateToken(anyString(), anyString(), anyString(), anyString()))
                .thenReturn("jwt-token-here");
        when(jwtUtil.getExpirationTime()).thenReturn(3600000L);

        // When
        ProviderLoginResponse response = providerService.loginProvider(validLoginRequest);

        // Then
        assertTrue(response.isSuccess());
        assertEquals("Login successful", response.getMessage());
        assertNotNull(response.getData());
        assertEquals("jwt-token-here", response.getData().getAccessToken());
        assertEquals(3600000L, response.getData().getExpiresIn());
        assertEquals("Bearer", response.getData().getTokenType());
        
        // Verify provider info
        assertNotNull(response.getData().getProvider());
        assertEquals("john.doe@example.com", response.getData().getProvider().getEmail());
        assertEquals("John", response.getData().getProvider().getFirstName());
        assertEquals("Doe", response.getData().getProvider().getLastName());
        assertEquals("Cardiology", response.getData().getProvider().getSpecialization());
        assertEquals("LIC123456", response.getData().getProvider().getLicenseNumber());
        assertEquals(10, response.getData().getProvider().getYearsOfExperience());
        assertEquals(Provider.VerificationStatus.PENDING, response.getData().getProvider().getVerificationStatus());
        assertTrue(response.getData().getProvider().isActive());

        // Verify clinic address
        assertNotNull(response.getData().getProvider().getClinicAddress());
        assertEquals("123 Medical Center Dr", response.getData().getProvider().getClinicAddress().getStreet());
        assertEquals("New York", response.getData().getProvider().getClinicAddress().getCity());
        assertEquals("NY", response.getData().getProvider().getClinicAddress().getState());
        assertEquals("10001", response.getData().getProvider().getClinicAddress().getZip());

        verify(providerRepository).findByEmail("john.doe@example.com");
        verify(passwordEncoder).matches("SecurePass123!", "hashedPassword");
        verify(jwtUtil).generateToken(mockProvider.getId().toString(), "john.doe@example.com", "PROVIDER", "Cardiology");
        verify(jwtUtil).getExpirationTime();
    }

    @Test
    void loginProvider_ProviderNotFound() {
        // Given
        when(providerRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        // When
        ProviderLoginResponse response = providerService.loginProvider(validLoginRequest);

        // Then
        assertFalse(response.isSuccess());
        assertEquals("Invalid email or password", response.getMessage());
        assertNull(response.getData());

        verify(providerRepository).findByEmail("john.doe@example.com");
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtUtil, never()).generateToken(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void loginProvider_InvalidPassword() {
        // Given
        when(providerRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(mockProvider));
        when(passwordEncoder.matches("WrongPassword123!", "hashedPassword")).thenReturn(false);

        // When
        validLoginRequest.setPassword("WrongPassword123!");
        ProviderLoginResponse response = providerService.loginProvider(validLoginRequest);

        // Then
        assertFalse(response.isSuccess());
        assertEquals("Invalid email or password", response.getMessage());
        assertNull(response.getData());

        verify(providerRepository).findByEmail("john.doe@example.com");
        verify(passwordEncoder).matches("WrongPassword123!", "hashedPassword");
        verify(jwtUtil, never()).generateToken(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void loginProvider_InactiveAccount() {
        // Given
        mockProvider.setIsActive(false);
        when(providerRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(mockProvider));

        // When
        ProviderLoginResponse response = providerService.loginProvider(validLoginRequest);

        // Then
        assertFalse(response.isSuccess());
        assertEquals("Account is deactivated. Please contact support.", response.getMessage());
        assertNull(response.getData());

        verify(providerRepository).findByEmail("john.doe@example.com");
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtUtil, never()).generateToken(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void loginProvider_EmptyEmail() {
        // Given
        validLoginRequest.setEmail("");

        // When
        ProviderLoginResponse response = providerService.loginProvider(validLoginRequest);

        // Then
        assertFalse(response.isSuccess());
        assertEquals("Invalid email or password", response.getMessage());
        assertNull(response.getData());

        verify(providerRepository).findByEmail("");
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtUtil, never()).generateToken(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void loginProvider_EmptyPassword() {
        // Given
        validLoginRequest.setPassword("");

        // When
        ProviderLoginResponse response = providerService.loginProvider(validLoginRequest);

        // Then
        assertFalse(response.isSuccess());
        assertEquals("Invalid email or password", response.getMessage());
        assertNull(response.getData());

        verify(providerRepository).findByEmail("john.doe@example.com");
        verify(passwordEncoder).matches("", "hashedPassword");
        verify(jwtUtil, never()).generateToken(anyString(), anyString(), anyString(), anyString());
    }

    private Provider createMockProvider() {
        Provider provider = new Provider();
        provider.setId(UUID.randomUUID());
        provider.setFirstName("John");
        provider.setLastName("Doe");
        provider.setEmail("john.doe@example.com");
        provider.setPhoneNumber("+1234567890");
        provider.setPasswordHash("hashedPassword");
        provider.setSpecialization("Cardiology");
        provider.setLicenseNumber("LIC123456");
        provider.setYearsOfExperience(10);
        provider.setVerificationStatus(Provider.VerificationStatus.PENDING);
        provider.setIsActive(true);
        provider.setCreatedAt(LocalDateTime.now());
        provider.setUpdatedAt(LocalDateTime.now());

        Provider.ClinicAddress clinicAddress = new Provider.ClinicAddress();
        clinicAddress.setStreet("123 Medical Center Dr");
        clinicAddress.setCity("New York");
        clinicAddress.setState("NY");
        clinicAddress.setZip("10001");
        provider.setClinicAddress(clinicAddress);

        return provider;
    }
} 