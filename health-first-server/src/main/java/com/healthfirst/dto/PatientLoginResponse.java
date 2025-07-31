package com.healthfirst.dto;

import com.healthfirst.entity.Patient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientLoginResponse {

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
        private PatientInfo patient;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PatientInfo {
        private String id;
        private String firstName;
        private String lastName;
        private String email;
        private String phoneNumber;
        private LocalDate dateOfBirth;
        private Patient.Gender gender;
        private AddressInfo address;
        private EmergencyContactInfo emergencyContact;
        private List<String> medicalHistory;
        private InsuranceInfo insuranceInfo;
        private boolean emailVerified;
        private boolean phoneVerified;
        private boolean isActive;
        private LocalDateTime createdAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AddressInfo {
        private String street;
        private String city;
        private String state;
        private String zip;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmergencyContactInfo {
        private String name;
        private String phone;
        private String relationship;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InsuranceInfo {
        private String provider;
        private String policyNumber;
    }
} 