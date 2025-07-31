package com.healthfirst.dto;

import com.healthfirst.entity.Provider;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProviderRegistrationResponse {
    
    private boolean success;
    private String message;
    private ProviderInfo provider;
    private LocalDateTime timestamp;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProviderInfo {
        private UUID id;
        private String firstName;
        private String lastName;
        private String email;
        private String phoneNumber;
        private String specialization;
        private String licenseNumber;
        private Integer yearsOfExperience;
        private ClinicAddressInfo clinicAddress;
        private Provider.VerificationStatus verificationStatus;
        private boolean isActive;
        private LocalDateTime createdAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClinicAddressInfo {
        private String street;
        private String city;
        private String state;
        private String zip;
    }
} 