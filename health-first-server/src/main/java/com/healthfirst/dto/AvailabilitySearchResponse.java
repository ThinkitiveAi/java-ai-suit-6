package com.healthfirst.dto;

import com.healthfirst.entity.Availability;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilitySearchResponse {

    private boolean success;
    private String message;
    private SearchData data;
    private LocalDateTime timestamp;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SearchData {
        private SearchCriteria searchCriteria;
        private int totalResults;
        private List<SearchResult> results;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SearchCriteria {
        private LocalDate date;
        private String specialization;
        private String location;
        private String appointmentType;
        private Boolean insuranceAccepted;
        private BigDecimal maxPrice;
        private String timezone;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SearchResult {
        private ProviderInfo provider;
        private List<AvailableSlot> availableSlots;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProviderInfo {
        private String id;
        private String name;
        private String specialization;
        private Integer yearsOfExperience;
        private Double rating;
        private String clinicAddress;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AvailableSlot {
        private String slotId;
        private LocalDate date;
        private LocalTime startTime;
        private LocalTime endTime;
        private Availability.AppointmentType appointmentType;
        private LocationInfo location;
        private PricingInfo pricing;
        private List<String> specialRequirements;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationInfo {
        private Availability.Location.LocationType type;
        private String address;
        private String roomNumber;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PricingInfo {
        private BigDecimal baseFee;
        private Boolean insuranceAccepted;
        private String currency;
    }
} 