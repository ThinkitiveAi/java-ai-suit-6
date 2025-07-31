package com.healthfirst.controller;

import com.healthfirst.dto.AvailabilityRequest;
import com.healthfirst.dto.AvailabilityResponse;
import com.healthfirst.dto.AvailabilitySearchRequest;
import com.healthfirst.dto.AvailabilitySearchResponse;
import com.healthfirst.entity.Availability;
import com.healthfirst.service.AvailabilityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/availability")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    @PostMapping("/provider")
    public ResponseEntity<AvailabilityResponse> createAvailability(
            @RequestParam UUID providerId,
            @Valid @RequestBody AvailabilityRequest request) {
        
        log.info("Received availability creation request for provider: {}", providerId);
        
        try {
            AvailabilityResponse response = availabilityService.createAvailability(providerId, request);
            log.info("Availability created successfully for provider: {}", providerId);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (IllegalArgumentException e) {
            log.warn("Invalid request for availability creation: {}", e.getMessage());
            AvailabilityResponse errorResponse = new AvailabilityResponse(
                false, e.getMessage(), null, java.time.LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            
        } catch (IllegalStateException e) {
            log.warn("Conflict during availability creation: {}", e.getMessage());
            AvailabilityResponse errorResponse = new AvailabilityResponse(
                false, e.getMessage(), null, java.time.LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
            
        } catch (Exception e) {
            log.error("Unexpected error during availability creation for provider: {}", providerId, e);
            AvailabilityResponse errorResponse = new AvailabilityResponse(
                false, "An unexpected error occurred during availability creation. Please try again.",
                null, java.time.LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/provider/{providerId}")
    public ResponseEntity<AvailabilitySearchResponse> getProviderAvailability(
            @PathVariable UUID providerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Availability.AvailabilityStatus status,
            @RequestParam(required = false, defaultValue = "UTC") String timezone) {
        
        log.info("Getting availability for provider: {}, date range: {} to {}", providerId, startDate, endDate);
        
        try {
            AvailabilitySearchResponse response = availabilityService.getProviderAvailability(
                providerId, startDate, endDate, status, timezone);
            log.info("Retrieved availability successfully for provider: {}", providerId);
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.warn("Invalid request for availability retrieval: {}", e.getMessage());
            AvailabilitySearchResponse errorResponse = new AvailabilitySearchResponse(
                false, e.getMessage(), null, java.time.LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            
        } catch (Exception e) {
            log.error("Unexpected error during availability retrieval for provider: {}", providerId, e);
            AvailabilitySearchResponse errorResponse = new AvailabilitySearchResponse(
                false, "An unexpected error occurred during availability retrieval. Please try again.",
                null, java.time.LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PutMapping("/slot/{slotId}")
    public ResponseEntity<AvailabilityResponse> updateAvailabilitySlot(
            @PathVariable UUID slotId,
            @Valid @RequestBody AvailabilityRequest request) {
        
        log.info("Received update request for availability slot: {}", slotId);
        
        try {
            AvailabilityResponse response = availabilityService.updateAvailabilitySlot(slotId, request);
            log.info("Updated availability slot successfully: {}", slotId);
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.warn("Invalid request for slot update: {}", e.getMessage());
            AvailabilityResponse errorResponse = new AvailabilityResponse(
                false, e.getMessage(), null, java.time.LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            
        } catch (IllegalStateException e) {
            log.warn("Conflict during slot update: {}", e.getMessage());
            AvailabilityResponse errorResponse = new AvailabilityResponse(
                false, e.getMessage(), null, java.time.LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
            
        } catch (Exception e) {
            log.error("Unexpected error during slot update: {}", slotId, e);
            AvailabilityResponse errorResponse = new AvailabilityResponse(
                false, "An unexpected error occurred during slot update. Please try again.",
                null, java.time.LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @DeleteMapping("/slot/{slotId}")
    public ResponseEntity<AvailabilityResponse> deleteAvailabilitySlot(
            @PathVariable UUID slotId,
            @RequestParam(required = false, defaultValue = "false") Boolean deleteRecurring,
            @RequestParam(required = false) String reason) {
        
        log.info("Received delete request for availability slot: {}, deleteRecurring: {}", slotId, deleteRecurring);
        
        try {
            AvailabilityResponse response = availabilityService.deleteAvailabilitySlot(slotId, deleteRecurring, reason);
            log.info("Deleted availability slot successfully: {}", slotId);
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.warn("Invalid request for slot deletion: {}", e.getMessage());
            AvailabilityResponse errorResponse = new AvailabilityResponse(
                false, e.getMessage(), null, java.time.LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            
        } catch (IllegalStateException e) {
            log.warn("Conflict during slot deletion: {}", e.getMessage());
            AvailabilityResponse errorResponse = new AvailabilityResponse(
                false, e.getMessage(), null, java.time.LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
            
        } catch (Exception e) {
            log.error("Unexpected error during slot deletion: {}", slotId, e);
            AvailabilityResponse errorResponse = new AvailabilityResponse(
                false, "An unexpected error occurred during slot deletion. Please try again.",
                null, java.time.LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<AvailabilitySearchResponse> searchAvailability(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String appointmentType,
            @RequestParam(required = false) Boolean insuranceAccepted,
            @RequestParam(required = false) java.math.BigDecimal maxPrice,
            @RequestParam(required = false, defaultValue = "UTC") String timezone,
            @RequestParam(required = false, defaultValue = "true") Boolean availableOnly) {
        
        log.info("Received availability search request with criteria: date={}, specialization={}, location={}", 
                date, specialization, location);
        
        try {
            AvailabilitySearchRequest request = new AvailabilitySearchRequest();
            request.setDate(date);
            request.setStartDate(startDate);
            request.setEndDate(endDate);
            request.setSpecialization(specialization);
            request.setLocation(location);
            request.setAppointmentType(appointmentType);
            request.setInsuranceAccepted(insuranceAccepted);
            request.setMaxPrice(maxPrice);
            request.setTimezone(timezone);
            request.setAvailableOnly(availableOnly);
            
            AvailabilitySearchResponse response = availabilityService.searchAvailability(request);
            log.info("Search completed successfully with {} results", response.getData().getTotalResults());
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.warn("Invalid search request: {}", e.getMessage());
            AvailabilitySearchResponse errorResponse = new AvailabilitySearchResponse(
                false, e.getMessage(), null, java.time.LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            
        } catch (Exception e) {
            log.error("Unexpected error during availability search", e);
            AvailabilitySearchResponse errorResponse = new AvailabilitySearchResponse(
                false, "An unexpected error occurred during search. Please try again.",
                null, java.time.LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Availability service is running");
    }
} 