package com.healthfirst.service;

import com.healthfirst.dto.ProviderRegistrationRequest;
import com.healthfirst.dto.ProviderRegistrationResponse;
import com.healthfirst.entity.Provider;
import com.healthfirst.repository.ProviderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProviderServiceTest {

    @Mock
    private ProviderRepository providerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private ProviderService providerService;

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
    void registerProvider_Success() {
        // Given
        when(providerRepository.existsByEmail(anyString())).thenReturn(false);
        when(providerRepository.existsByPhoneNumber(anyString())).thenReturn(false);
        when(providerRepository.existsByLicenseNumber(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        
        Provider savedProvider = createMockProvider();
        when(providerRepository.save(any(Provider.class))).thenReturn(savedProvider);

        // When
        ProviderRegistrationResponse response = providerService.registerProvider(validRequest);

        // Then
        assertTrue(response.isSuccess());
        assertEquals("Provider registered successfully. Verification pending.", response.getMessage());
        assertNotNull(response.getProvider());
        assertEquals("john.doe@example.com", response.getProvider().getEmail());
        assertEquals("John", response.getProvider().getFirstName());
        assertEquals("Doe", response.getProvider().getLastName());
        assertEquals("Cardiology", response.getProvider().getSpecialization());
        assertEquals("LIC123456", response.getProvider().getLicenseNumber());
        assertEquals(10, response.getProvider().getYearsOfExperience());
        assertEquals(Provider.VerificationStatus.PENDING, response.getProvider().getVerificationStatus());
        assertTrue(response.getProvider().isActive());

        // Verify clinic address
        assertNotNull(response.getProvider().getClinicAddress());
        assertEquals("123 Medical Center Dr", response.getProvider().getClinicAddress().getStreet());
        assertEquals("New York", response.getProvider().getClinicAddress().getCity());
        assertEquals("NY", response.getProvider().getClinicAddress().getState());
        assertEquals("10001", response.getProvider().getClinicAddress().getZip());

        verify(providerRepository).existsByEmail("john.doe@example.com");
        verify(providerRepository).existsByPhoneNumber("+1234567890");
        verify(providerRepository).existsByLicenseNumber("LIC123456");
        verify(passwordEncoder).encode("SecurePass123!");
        verify(providerRepository).save(any(Provider.class));
    }

    @Test
    void registerProvider_DuplicateEmail() {
        // Given
        when(providerRepository.existsByEmail(anyString())).thenReturn(true);

        // When
        ProviderRegistrationResponse response = providerService.registerProvider(validRequest);

        // Then
        assertFalse(response.isSuccess());
        assertEquals("Email address is already registered", response.getMessage());
        assertNull(response.getProvider());

        verify(providerRepository).existsByEmail("john.doe@example.com");
        verify(providerRepository, never()).save(any(Provider.class));
    }

    @Test
    void registerProvider_DuplicatePhoneNumber() {
        // Given
        when(providerRepository.existsByEmail(anyString())).thenReturn(false);
        when(providerRepository.existsByPhoneNumber(anyString())).thenReturn(true);

        // When
        ProviderRegistrationResponse response = providerService.registerProvider(validRequest);

        // Then
        assertFalse(response.isSuccess());
        assertEquals("Phone number is already registered", response.getMessage());
        assertNull(response.getProvider());

        verify(providerRepository).existsByEmail("john.doe@example.com");
        verify(providerRepository).existsByPhoneNumber("+1234567890");
        verify(providerRepository, never()).save(any(Provider.class));
    }

    @Test
    void registerProvider_DuplicateLicenseNumber() {
        // Given
        when(providerRepository.existsByEmail(anyString())).thenReturn(false);
        when(providerRepository.existsByPhoneNumber(anyString())).thenReturn(false);
        when(providerRepository.existsByLicenseNumber(anyString())).thenReturn(true);

        // When
        ProviderRegistrationResponse response = providerService.registerProvider(validRequest);

        // Then
        assertFalse(response.isSuccess());
        assertEquals("License number is already registered", response.getMessage());
        assertNull(response.getProvider());

        verify(providerRepository).existsByEmail("john.doe@example.com");
        verify(providerRepository).existsByPhoneNumber("+1234567890");
        verify(providerRepository).existsByLicenseNumber("LIC123456");
        verify(providerRepository, never()).save(any(Provider.class));
    }

    @Test
    void findByEmail_Exists() {
        // Given
        Provider provider = createMockProvider();
        when(providerRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(provider));

        // When
        Optional<Provider> result = providerService.findByEmail("john.doe@example.com");

        // Then
        assertTrue(result.isPresent());
        assertEquals("john.doe@example.com", result.get().getEmail());
        verify(providerRepository).findByEmail("john.doe@example.com");
    }

    @Test
    void findByEmail_NotExists() {
        // Given
        when(providerRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        // When
        Optional<Provider> result = providerService.findByEmail("nonexistent@example.com");

        // Then
        assertFalse(result.isPresent());
        verify(providerRepository).findByEmail("nonexistent@example.com");
    }

    private Provider createMockProvider() {
        Provider provider = new Provider();
        provider.setId(java.util.UUID.randomUUID());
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
        provider.setCreatedAt(java.time.LocalDateTime.now());
        provider.setUpdatedAt(java.time.LocalDateTime.now());

        Provider.ClinicAddress clinicAddress = new Provider.ClinicAddress();
        clinicAddress.setStreet("123 Medical Center Dr");
        clinicAddress.setCity("New York");
        clinicAddress.setState("NY");
        clinicAddress.setZip("10001");
        provider.setClinicAddress(clinicAddress);

        return provider;
    }
} 