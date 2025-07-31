package com.healthfirst.service;

import com.healthfirst.dto.PatientLoginRequest;
import com.healthfirst.dto.PatientLoginResponse;
import com.healthfirst.dto.PatientRegistrationRequest;
import com.healthfirst.dto.PatientRegistrationResponse;
import com.healthfirst.entity.Patient;
import com.healthfirst.repository.PatientRepository;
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
public class PatientService {

    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public PatientRegistrationResponse registerPatient(PatientRegistrationRequest request) {
        log.info("Registering new patient with email: {}", request.getEmail());
        
        // Check for existing patient with same email or phone
        if (patientRepository.existsByEmail(request.getEmail())) {
            log.warn("Registration failed: Email already exists: {}", request.getEmail());
            return createErrorResponse("Email address is already registered");
        }
        
        if (patientRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            log.warn("Registration failed: Phone number already exists: {}", request.getPhoneNumber());
            return createErrorResponse("Phone number is already registered");
        }

        // Create new patient
        Patient patient = new Patient();
        patient.setFirstName(request.getFirstName());
        patient.setLastName(request.getLastName());
        patient.setEmail(request.getEmail());
        patient.setPhoneNumber(request.getPhoneNumber());
        patient.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setGender(request.getGender());
        
        // Set address
        Patient.Address address = new Patient.Address();
        address.setStreet(request.getAddress().getStreet());
        address.setCity(request.getAddress().getCity());
        address.setState(request.getAddress().getState());
        address.setZip(request.getAddress().getZip());
        patient.setAddress(address);

        // Set emergency contact (optional)
        if (request.getEmergencyContact() != null) {
            Patient.EmergencyContact emergencyContact = new Patient.EmergencyContact();
            emergencyContact.setName(request.getEmergencyContact().getName());
            emergencyContact.setPhone(request.getEmergencyContact().getPhone());
            emergencyContact.setRelationship(request.getEmergencyContact().getRelationship());
            patient.setEmergencyContact(emergencyContact);
        }

        // Set medical history (optional)
        if (request.getMedicalHistory() != null && !request.getMedicalHistory().isEmpty()) {
            patient.setMedicalHistory(request.getMedicalHistory());
        }

        // Set insurance info (optional)
        if (request.getInsuranceInfo() != null) {
            Patient.InsuranceInfo insuranceInfo = new Patient.InsuranceInfo();
            insuranceInfo.setProvider(request.getInsuranceInfo().getProvider());
            insuranceInfo.setPolicyNumber(request.getInsuranceInfo().getPolicyNumber());
            patient.setInsuranceInfo(insuranceInfo);
        }

        // Save patient
        Patient savedPatient = patientRepository.save(patient);
        log.info("Patient registered successfully with ID: {}", savedPatient.getId());

        return createSuccessResponse(savedPatient);
    }

    private PatientRegistrationResponse createSuccessResponse(Patient patient) {
        PatientRegistrationResponse.PatientData patientData = new PatientRegistrationResponse.PatientData();
        patientData.setPatientId(patient.getId().toString());
        patientData.setEmail(patient.getEmail());
        patientData.setPhoneNumber(patient.getPhoneNumber());
        patientData.setEmailVerified(patient.getEmailVerified());
        patientData.setPhoneVerified(patient.getPhoneVerified());

        return new PatientRegistrationResponse(
            true,
            "Patient registered successfully. Verification email sent.",
            patientData,
            LocalDateTime.now()
        );
    }

    private PatientRegistrationResponse createErrorResponse(String message) {
        return new PatientRegistrationResponse(
            false,
            message,
            null,
            LocalDateTime.now()
        );
    }

    public Optional<Patient> findByEmail(String email) {
        return patientRepository.findByEmail(email);
    }

    public Optional<Patient> findById(java.util.UUID id) {
        return patientRepository.findById(id);
    }

    public boolean existsByEmail(String email) {
        return patientRepository.existsByEmail(email);
    }

    public boolean existsByPhoneNumber(String phoneNumber) {
        return patientRepository.existsByPhoneNumber(phoneNumber);
    }

    @Transactional(readOnly = true)
    public PatientLoginResponse loginPatient(PatientLoginRequest request) {
        log.info("Patient login attempt for email: {}", request.getEmail());
        
        // Find patient by email
        Optional<Patient> patientOpt = patientRepository.findByEmail(request.getEmail());
        
        if (patientOpt.isEmpty()) {
            log.warn("Login failed: Patient not found with email: {}", request.getEmail());
            return createLoginErrorResponse("Invalid email or password");
        }
        
        Patient patient = patientOpt.get();
        
        // Check if patient is active
        if (!patient.getIsActive()) {
            log.warn("Login failed: Inactive patient account: {}", request.getEmail());
            return createLoginErrorResponse("Account is deactivated. Please contact support.");
        }
        
        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), patient.getPasswordHash())) {
            log.warn("Login failed: Invalid password for email: {}", request.getEmail());
            return createLoginErrorResponse("Invalid email or password");
        }
        
        // Generate JWT token
        String token = jwtUtil.generatePatientToken(
            patient.getId().toString(),
            patient.getEmail(),
            "PATIENT"
        );
        
        log.info("Patient login successful for email: {}", request.getEmail());
        
        return createLoginSuccessResponse(patient, token);
    }

    private PatientLoginResponse createLoginSuccessResponse(Patient patient, String token) {
        PatientLoginResponse.LoginData loginData = new PatientLoginResponse.LoginData();
        loginData.setAccessToken(token);
        loginData.setExpiresIn(jwtUtil.getPatientExpirationTime());
        loginData.setTokenType("Bearer");
        loginData.setPatient(createPatientInfo(patient));

        return new PatientLoginResponse(
            true,
            "Login successful",
            loginData,
            LocalDateTime.now()
        );
    }

    private PatientLoginResponse createLoginErrorResponse(String message) {
        return new PatientLoginResponse(
            false,
            message,
            null,
            LocalDateTime.now()
        );
    }

    private PatientLoginResponse.PatientInfo createPatientInfo(Patient patient) {
        PatientLoginResponse.PatientInfo patientInfo = new PatientLoginResponse.PatientInfo();
        patientInfo.setId(patient.getId().toString());
        patientInfo.setFirstName(patient.getFirstName());
        patientInfo.setLastName(patient.getLastName());
        patientInfo.setEmail(patient.getEmail());
        patientInfo.setPhoneNumber(patient.getPhoneNumber());
        patientInfo.setDateOfBirth(patient.getDateOfBirth());
        patientInfo.setGender(patient.getGender());
        patientInfo.setEmailVerified(patient.getEmailVerified());
        patientInfo.setPhoneVerified(patient.getPhoneVerified());
        patientInfo.setActive(patient.getIsActive());
        patientInfo.setCreatedAt(patient.getCreatedAt());

        // Set address info
        if (patient.getAddress() != null) {
            PatientLoginResponse.AddressInfo addressInfo = new PatientLoginResponse.AddressInfo();
            addressInfo.setStreet(patient.getAddress().getStreet());
            addressInfo.setCity(patient.getAddress().getCity());
            addressInfo.setState(patient.getAddress().getState());
            addressInfo.setZip(patient.getAddress().getZip());
            patientInfo.setAddress(addressInfo);
        }

        // Set emergency contact info
        if (patient.getEmergencyContact() != null) {
            PatientLoginResponse.EmergencyContactInfo emergencyContactInfo = new PatientLoginResponse.EmergencyContactInfo();
            emergencyContactInfo.setName(patient.getEmergencyContact().getName());
            emergencyContactInfo.setPhone(patient.getEmergencyContact().getPhone());
            emergencyContactInfo.setRelationship(patient.getEmergencyContact().getRelationship());
            patientInfo.setEmergencyContact(emergencyContactInfo);
        }

        // Set medical history
        if (patient.getMedicalHistory() != null) {
            patientInfo.setMedicalHistory(patient.getMedicalHistory());
        }

        // Set insurance info
        if (patient.getInsuranceInfo() != null) {
            PatientLoginResponse.InsuranceInfo insuranceInfo = new PatientLoginResponse.InsuranceInfo();
            insuranceInfo.setProvider(patient.getInsuranceInfo().getProvider());
            insuranceInfo.setPolicyNumber(patient.getInsuranceInfo().getPolicyNumber());
            patientInfo.setInsuranceInfo(insuranceInfo);
        }

        return patientInfo;
    }
} 