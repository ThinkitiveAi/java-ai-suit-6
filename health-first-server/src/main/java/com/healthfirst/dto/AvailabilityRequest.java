package com.healthfirst.dto;

import com.healthfirst.entity.Availability;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityRequest {

    @NotNull(message = "Date is required")
    private LocalDate date;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    private LocalTime endTime;

    @NotBlank(message = "Timezone is required")
    private String timezone;

    @Min(value = 15, message = "Slot duration must be at least 15 minutes")
    @Max(value = 480, message = "Slot duration cannot exceed 8 hours")
    private Integer slotDuration = 30;

    @Min(value = 0, message = "Break duration cannot be negative")
    @Max(value = 120, message = "Break duration cannot exceed 2 hours")
    private Integer breakDuration = 0;

    private Boolean isRecurring = false;

    private Availability.RecurrencePattern recurrencePattern;

    private LocalDate recurrenceEndDate;

    @Min(value = 1, message = "Maximum appointments per slot must be at least 1")
    @Max(value = 10, message = "Maximum appointments per slot cannot exceed 10")
    private Integer maxAppointmentsPerSlot = 1;

    private Availability.AppointmentType appointmentType = Availability.AppointmentType.CONSULTATION;

    @Valid
    @NotNull(message = "Location is required")
    private LocationDto location;

    @Valid
    private PricingDto pricing;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;

    private List<String> specialRequirements;

    private Availability.AvailabilityStatus status = Availability.AvailabilityStatus.AVAILABLE;

    // Custom validation for time range
    @AssertTrue(message = "End time must be after start time")
    public boolean isTimeRangeValid() {
        if (startTime == null || endTime == null) {
            return false;
        }
        return endTime.isAfter(startTime);
    }

    // Custom validation for slot duration
    @AssertTrue(message = "Slot duration must be a factor of the total time range")
    public boolean isSlotDurationValid() {
        if (startTime == null || endTime == null || slotDuration == null) {
            return false;
        }
        
        long totalMinutes = java.time.Duration.between(startTime, endTime).toMinutes();
        return totalMinutes % slotDuration == 0;
    }

    // Custom validation for recurrence
    @AssertTrue(message = "Recurrence end date must be after the start date")
    public boolean isRecurrenceValid() {
        if (!isRecurring || recurrenceEndDate == null || date == null) {
            return true; // Not recurring or no end date specified
        }
        return recurrenceEndDate.isAfter(date) || recurrenceEndDate.isEqual(date);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationDto {
        
        @NotNull(message = "Location type is required")
        private Availability.Location.LocationType type;

        @NotBlank(message = "Address is required")
        @Size(max = 500, message = "Address cannot exceed 500 characters")
        private String address;

        @Size(max = 50, message = "Room number cannot exceed 50 characters")
        private String roomNumber;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PricingDto {
        
        @DecimalMin(value = "0.0", inclusive = false, message = "Base fee must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "Base fee must have at most 10 digits and 2 decimal places")
        private BigDecimal baseFee;

        private Boolean insuranceAccepted = false;

        @Size(max = 3, message = "Currency code cannot exceed 3 characters")
        private String currency = "USD";
    }
} 