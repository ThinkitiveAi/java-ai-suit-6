package com.healthfirst.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilitySearchRequest {

    private LocalDate date;
    private LocalDate startDate;
    private LocalDate endDate;
    private String specialization;
    private String location;
    private String appointmentType;
    private Boolean insuranceAccepted;
    private BigDecimal maxPrice;
    private String timezone;
    private Boolean availableOnly = true;
    private String providerId;
    private String patientId;
} 