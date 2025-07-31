package com.healthfirst.controller;

import com.healthfirst.dto.PatientLoginRequest;
import com.healthfirst.dto.PatientLoginResponse;
import com.healthfirst.dto.PatientRegistrationRequest;
import com.healthfirst.dto.PatientRegistrationResponse;
import com.healthfirst.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/patients")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class PatientController {

    private final PatientService patientService;

    @PostMapping("/register")
    public ResponseEntity<PatientRegistrationResponse> registerPatient(
            @Valid @RequestBody PatientRegistrationRequest request) {
        
        log.info("Received patient registration request for email: {}", request.getEmail());
        
        try {
            PatientRegistrationResponse response = patientService.registerPatient(request);
            
            if (response.isSuccess()) {
                log.info("Patient registration successful for email: {}", request.getEmail());
                return ResponseEntity.status(HttpStatus.CREATED).body(response);
            } else {
                log.warn("Patient registration failed for email: {} - {}", request.getEmail(), response.getMessage());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            }
            
        } catch (Exception e) {
            log.error("Unexpected error during patient registration for email: {}", request.getEmail(), e);
            PatientRegistrationResponse errorResponse = new PatientRegistrationResponse(
                false,
                "An unexpected error occurred during registration. Please try again.",
                null,
                java.time.LocalDateTime.now()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<PatientLoginResponse> loginPatient(
            @Valid @RequestBody PatientLoginRequest request) {
        
        log.info("Received patient login request for email: {}", request.getEmail());
        
        try {
            PatientLoginResponse response = patientService.loginPatient(request);
            
            if (response.isSuccess()) {
                log.info("Patient login successful for email: {}", request.getEmail());
                return ResponseEntity.ok(response);
            } else {
                log.warn("Patient login failed for email: {} - {}", request.getEmail(), response.getMessage());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
        } catch (Exception e) {
            log.error("Unexpected error during patient login for email: {}", request.getEmail(), e);
            PatientLoginResponse errorResponse = new PatientLoginResponse(
                false,
                "An unexpected error occurred during login. Please try again.",
                null,
                java.time.LocalDateTime.now()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Patient service is running");
    }
} 