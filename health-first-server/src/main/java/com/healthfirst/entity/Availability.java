package com.healthfirst.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "provider_availability")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Availability {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull(message = "Provider ID is required")
    @Column(name = "provider_id", nullable = false)
    private UUID providerId;

    @NotNull(message = "Date is required")
    @Column(nullable = false)
    private LocalDate date;

    @NotNull(message = "Start time is required")
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @NotBlank(message = "Timezone is required")
    @Column(nullable = false)
    private String timezone;

    @Column(name = "is_recurring", nullable = false)
    private Boolean isRecurring = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "recurrence_pattern")
    private RecurrencePattern recurrencePattern;

    @Column(name = "recurrence_end_date")
    private LocalDate recurrenceEndDate;

    @Min(value = 15, message = "Slot duration must be at least 15 minutes")
    @Max(value = 480, message = "Slot duration cannot exceed 8 hours")
    @Column(name = "slot_duration", nullable = false)
    private Integer slotDuration = 30;

    @Min(value = 0, message = "Break duration cannot be negative")
    @Max(value = 120, message = "Break duration cannot exceed 2 hours")
    @Column(name = "break_duration", nullable = false)
    private Integer breakDuration = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AvailabilityStatus status = AvailabilityStatus.AVAILABLE;

    @Min(value = 1, message = "Maximum appointments per slot must be at least 1")
    @Max(value = 10, message = "Maximum appointments per slot cannot exceed 10")
    @Column(name = "max_appointments_per_slot", nullable = false)
    private Integer maxAppointmentsPerSlot = 1;

    @Min(value = 0, message = "Current appointments cannot be negative")
    @Column(name = "current_appointments", nullable = false)
    private Integer currentAppointments = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "appointment_type", nullable = false)
    private AppointmentType appointmentType = AppointmentType.CONSULTATION;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "type", column = @Column(name = "location_type")),
        @AttributeOverride(name = "address", column = @Column(name = "location_address")),
        @AttributeOverride(name = "roomNumber", column = @Column(name = "location_room_number"))
    })
    private Location location;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "baseFee", column = @Column(name = "pricing_base_fee")),
        @AttributeOverride(name = "insuranceAccepted", column = @Column(name = "pricing_insurance_accepted")),
        @AttributeOverride(name = "currency", column = @Column(name = "pricing_currency"))
    })
    private Pricing pricing;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    @Column(columnDefinition = "TEXT")
    private String notes;

    @ElementCollection
    @CollectionTable(name = "availability_special_requirements", joinColumns = @JoinColumn(name = "availability_id"))
    @Column(name = "requirement")
    private List<String> specialRequirements;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public enum AvailabilityStatus {
        AVAILABLE, BOOKED, CANCELLED, BLOCKED, MAINTENANCE
    }

    public enum AppointmentType {
        CONSULTATION, FOLLOW_UP, EMERGENCY, TELEMEDICINE
    }

    public enum RecurrencePattern {
        DAILY, WEEKLY, MONTHLY
    }

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Location {
        
        @Enumerated(EnumType.STRING)
        @Column(name = "location_type")
        private LocationType type;

        @Size(max = 500, message = "Address cannot exceed 500 characters")
        private String address;

        @Size(max = 50, message = "Room number cannot exceed 50 characters")
        private String roomNumber;

        public enum LocationType {
            CLINIC, HOSPITAL, TELEMEDICINE, HOME_VISIT
        }
    }

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Pricing {
        
        @DecimalMin(value = "0.0", inclusive = false, message = "Base fee must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "Base fee must have at most 10 digits and 2 decimal places")
        private BigDecimal baseFee;

        @Column(name = "pricing_insurance_accepted")
        private Boolean insuranceAccepted = false;

        @Size(max = 3, message = "Currency code cannot exceed 3 characters")
        private String currency = "USD";
    }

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

    // Custom validation for appointments
    @AssertTrue(message = "Current appointments cannot exceed maximum appointments per slot")
    public boolean isAppointmentCountValid() {
        if (currentAppointments == null || maxAppointmentsPerSlot == null) {
            return false;
        }
        return currentAppointments <= maxAppointmentsPerSlot;
    }
} 