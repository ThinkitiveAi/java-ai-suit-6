package com.healthfirst.dto;

import com.healthfirst.entity.Provider;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProviderLoginResponse {

    private boolean success;
    private String message;
    private LoginData data;
    private LocalDateTime timestamp;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginData {
        private String accessToken;
        private long expiresIn;
        private String tokenType;
        private ProviderInfo provider;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProviderInfo {
        private String id;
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