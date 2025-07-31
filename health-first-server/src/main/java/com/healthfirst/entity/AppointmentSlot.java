package com.healthfirst.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;
import jakarta.validation.constraints.AssertTrue;

@Entity
@Table(name = "appointment_slots")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class AppointmentSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull(message = "Availability ID is required")
    @Column(name = "availability_id", nullable = false)
    private UUID availabilityId;

    @NotNull(message = "Provider ID is required")
    @Column(name = "provider_id", nullable = false)
    private UUID providerId;

    @NotNull(message = "Slot start time is required")
    @Column(name = "slot_start_time", nullable = false)
    private LocalDateTime slotStartTime;

    @NotNull(message = "Slot end time is required")
    @Column(name = "slot_end_time", nullable = false)
    private LocalDateTime slotEndTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Availability.AvailabilityStatus status = Availability.AvailabilityStatus.AVAILABLE;

    @Column(name = "patient_id")
    private UUID patientId;

    @Enumerated(EnumType.STRING)
    @Column(name = "appointment_type", nullable = false)
    private Availability.AppointmentType appointmentType = Availability.AppointmentType.CONSULTATION;

    @Column(name = "booking_reference", unique = true)
    private String bookingReference;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Custom validation for slot time range
    @AssertTrue(message = "Slot end time must be after start time")
    public boolean isSlotTimeRangeValid() {
        if (slotStartTime == null || slotEndTime == null) {
            return false;
        }
        return slotEndTime.isAfter(slotStartTime);
    }

    // Custom validation for booking reference format
    @AssertTrue(message = "Booking reference must be in valid format")
    public boolean isBookingReferenceValid() {
        if (bookingReference == null) {
            return true; // Can be null for available slots
        }
        return bookingReference.matches("^[A-Z]{2}\\d{8}$"); // Format: XX12345678
    }
} 