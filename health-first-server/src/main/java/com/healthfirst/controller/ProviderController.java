package com.healthfirst.controller;

import com.healthfirst.dto.ProviderLoginRequest;
import com.healthfirst.dto.ProviderLoginResponse;
import com.healthfirst.dto.ProviderRegistrationRequest;
import com.healthfirst.dto.ProviderRegistrationResponse;
import com.healthfirst.service.ProviderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/providers")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ProviderController {

    private final ProviderService providerService;

    @PostMapping("/register")
    public ResponseEntity<ProviderRegistrationResponse> registerProvider(
            @Valid @RequestBody ProviderRegistrationRequest request) {
        
        log.info("Received provider registration request for email: {}", request.getEmail());
        
        try {
            ProviderRegistrationResponse response = providerService.registerProvider(request);
            
            if (response.isSuccess()) {
                log.info("Provider registration successful for email: {}", request.getEmail());
                return ResponseEntity.status(HttpStatus.CREATED).body(response);
            } else {
                log.warn("Provider registration failed for email: {} - {}", request.getEmail(), response.getMessage());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            }
            
        } catch (Exception e) {
            log.error("Unexpected error during provider registration for email: {}", request.getEmail(), e);
            ProviderRegistrationResponse errorResponse = new ProviderRegistrationResponse(
                false,
                "An unexpected error occurred during registration. Please try again.",
                null,
                java.time.LocalDateTime.now()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ProviderLoginResponse> loginProvider(
            @Valid @RequestBody ProviderLoginRequest request) {
        
        log.info("Received provider login request for email: {}", request.getEmail());
        
        try {
            ProviderLoginResponse response = providerService.loginProvider(request);
            
            if (response.isSuccess()) {
                log.info("Provider login successful for email: {}", request.getEmail());
                return ResponseEntity.ok(response);
            } else {
                log.warn("Provider login failed for email: {} - {}", request.getEmail(), response.getMessage());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
        } catch (Exception e) {
            log.error("Unexpected error during provider login for email: {}", request.getEmail(), e);
            ProviderLoginResponse errorResponse = new ProviderLoginResponse(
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
        return ResponseEntity.ok("Provider service is running");
    }
} 