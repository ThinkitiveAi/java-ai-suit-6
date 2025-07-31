package com.healthfirst.service;

import com.healthfirst.dto.ProviderLoginRequest;
import com.healthfirst.dto.ProviderLoginResponse;
import com.healthfirst.dto.ProviderRegistrationRequest;
import com.healthfirst.dto.ProviderRegistrationResponse;
import com.healthfirst.entity.Provider;
import com.healthfirst.repository.ProviderRepository;
import com.healthfirst.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProviderService {

    private final ProviderRepository providerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public ProviderRegistrationResponse registerProvider(ProviderRegistrationRequest request) {
        log.info("Registering new provider with email: {}", request.getEmail());
        
        // Check for existing provider with same email, phone, or license
        if (providerRepository.existsByEmail(request.getEmail())) {
            log.warn("Registration failed: Email already exists: {}", request.getEmail());
            return createErrorResponse("Email address is already registered");
        }
        
        if (providerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            log.warn("Registration failed: Phone number already exists: {}", request.getPhoneNumber());
            return createErrorResponse("Phone number is already registered");
        }
        
        if (providerRepository.existsByLicenseNumber(request.getLicenseNumber())) {
            log.warn("Registration failed: License number already exists: {}", request.getLicenseNumber());
            return createErrorResponse("License number is already registered");
        }

        // Create new provider
        Provider provider = new Provider();
        provider.setFirstName(request.getFirstName());
        provider.setLastName(request.getLastName());
        provider.setEmail(request.getEmail());
        provider.setPhoneNumber(request.getPhoneNumber());
        provider.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        provider.setSpecialization(request.getSpecialization());
        provider.setLicenseNumber(request.getLicenseNumber());
        provider.setYearsOfExperience(request.getYearsOfExperience());
        
        // Set clinic address
        Provider.ClinicAddress clinicAddress = new Provider.ClinicAddress();
        clinicAddress.setStreet(request.getClinicAddress().getStreet());
        clinicAddress.setCity(request.getClinicAddress().getCity());
        clinicAddress.setState(request.getClinicAddress().getState());
        clinicAddress.setZip(request.getClinicAddress().getZip());
        provider.setClinicAddress(clinicAddress);

        // Save provider
        Provider savedProvider = providerRepository.save(provider);
        log.info("Provider registered successfully with ID: {}", savedProvider.getId());

        return createSuccessResponse(savedProvider);
    }

    @Transactional(readOnly = true)
    public ProviderLoginResponse loginProvider(ProviderLoginRequest request) {
        log.info("Provider login attempt for email: {}", request.getEmail());
        
        // Find provider by email
        Optional<Provider> providerOpt = providerRepository.findByEmail(request.getEmail());
        
        if (providerOpt.isEmpty()) {
            log.warn("Login failed: Provider not found with email: {}", request.getEmail());
            return createLoginErrorResponse("Invalid email or password");
        }
        
        Provider provider = providerOpt.get();
        
        // Check if provider is active
        if (!provider.getIsActive()) {
            log.warn("Login failed: Inactive provider account: {}", request.getEmail());
            return createLoginErrorResponse("Account is deactivated. Please contact support.");
        }
        
        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), provider.getPasswordHash())) {
            log.warn("Login failed: Invalid password for email: {}", request.getEmail());
            return createLoginErrorResponse("Invalid email or password");
        }
        
        // Generate JWT token
        String token = jwtUtil.generateToken(
            provider.getId().toString(),
            provider.getEmail(),
            "PROVIDER",
            provider.getSpecialization()
        );
        
        log.info("Provider login successful for email: {}", request.getEmail());
        
        return createLoginSuccessResponse(provider, token);
    }

    private ProviderLoginResponse createLoginSuccessResponse(Provider provider, String token) {
        ProviderLoginResponse.LoginData loginData = new ProviderLoginResponse.LoginData();
        loginData.setAccessToken(token);
        loginData.setExpiresIn(jwtUtil.getExpirationTime());
        loginData.setTokenType("Bearer");
        loginData.setProvider(createProviderInfo(provider));

        return new ProviderLoginResponse(
            true,
            "Login successful",
            loginData,
            LocalDateTime.now()
        );
    }

    private ProviderLoginResponse createLoginErrorResponse(String message) {
        return new ProviderLoginResponse(
            false,
            message,
            null,
            LocalDateTime.now()
        );
    }

    private ProviderLoginResponse.ProviderInfo createProviderInfo(Provider provider) {
        ProviderLoginResponse.ProviderInfo providerInfo = new ProviderLoginResponse.ProviderInfo();
        providerInfo.setId(provider.getId().toString());
        providerInfo.setFirstName(provider.getFirstName());
        providerInfo.setLastName(provider.getLastName());
        providerInfo.setEmail(provider.getEmail());
        providerInfo.setPhoneNumber(provider.getPhoneNumber());
        providerInfo.setSpecialization(provider.getSpecialization());
        providerInfo.setLicenseNumber(provider.getLicenseNumber());
        providerInfo.setYearsOfExperience(provider.getYearsOfExperience());
        providerInfo.setVerificationStatus(provider.getVerificationStatus());
        providerInfo.setActive(provider.getIsActive());
        providerInfo.setCreatedAt(provider.getCreatedAt());

        // Set clinic address info
        ProviderLoginResponse.ClinicAddressInfo clinicAddressInfo = new ProviderLoginResponse.ClinicAddressInfo();
        clinicAddressInfo.setStreet(provider.getClinicAddress().getStreet());
        clinicAddressInfo.setCity(provider.getClinicAddress().getCity());
        clinicAddressInfo.setState(provider.getClinicAddress().getState());
        clinicAddressInfo.setZip(provider.getClinicAddress().getZip());
        providerInfo.setClinicAddress(clinicAddressInfo);

        return providerInfo;
    }

    private ProviderRegistrationResponse createSuccessResponse(Provider provider) {
        ProviderRegistrationResponse.ProviderInfo providerInfo = new ProviderRegistrationResponse.ProviderInfo();
        providerInfo.setId(provider.getId());
        providerInfo.setFirstName(provider.getFirstName());
        providerInfo.setLastName(provider.getLastName());
        providerInfo.setEmail(provider.getEmail());
        providerInfo.setPhoneNumber(provider.getPhoneNumber());
        providerInfo.setSpecialization(provider.getSpecialization());
        providerInfo.setLicenseNumber(provider.getLicenseNumber());
        providerInfo.setYearsOfExperience(provider.getYearsOfExperience());
        providerInfo.setVerificationStatus(provider.getVerificationStatus());
        providerInfo.setActive(provider.getIsActive());
        providerInfo.setCreatedAt(provider.getCreatedAt());

        // Set clinic address info
        ProviderRegistrationResponse.ClinicAddressInfo clinicAddressInfo = new ProviderRegistrationResponse.ClinicAddressInfo();
        clinicAddressInfo.setStreet(provider.getClinicAddress().getStreet());
        clinicAddressInfo.setCity(provider.getClinicAddress().getCity());
        clinicAddressInfo.setState(provider.getClinicAddress().getState());
        clinicAddressInfo.setZip(provider.getClinicAddress().getZip());
        providerInfo.setClinicAddress(clinicAddressInfo);

        return new ProviderRegistrationResponse(
            true,
            "Provider registered successfully. Verification pending.",
            providerInfo,
            LocalDateTime.now()
        );
    }

    private ProviderRegistrationResponse createErrorResponse(String message) {
        return new ProviderRegistrationResponse(
            false,
            message,
            null,
            LocalDateTime.now()
        );
    }

    public Optional<Provider> findByEmail(String email) {
        return providerRepository.findByEmail(email);
    }

    public Optional<Provider> findById(java.util.UUID id) {
        return providerRepository.findById(id);
    }
} 