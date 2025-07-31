package com.healthfirst.repository;

import com.healthfirst.entity.AppointmentSlot;
import com.healthfirst.entity.Availability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface AppointmentSlotRepository extends JpaRepository<AppointmentSlot, UUID> {
    
    List<AppointmentSlot> findByAvailabilityIdOrderBySlotStartTimeAsc(UUID availabilityId);
    
    List<AppointmentSlot> findByProviderIdAndSlotStartTimeBetweenOrderBySlotStartTimeAsc(
        UUID providerId, LocalDateTime startTime, LocalDateTime endTime);
    
    List<AppointmentSlot> findByProviderIdAndStatusOrderBySlotStartTimeAsc(UUID providerId, Availability.AvailabilityStatus status);
    
    List<AppointmentSlot> findByPatientIdOrderBySlotStartTimeAsc(UUID patientId);
    
    @Query("SELECT a FROM AppointmentSlot a WHERE a.providerId = :providerId AND a.slotStartTime >= :startTime AND a.slotStartTime < :endTime")
    List<AppointmentSlot> findByProviderIdAndTimeRange(
        @Param("providerId") UUID providerId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
    
    @Query("SELECT a FROM AppointmentSlot a WHERE a.availabilityId = :availabilityId AND a.status = 'AVAILABLE'")
    List<AppointmentSlot> findAvailableSlotsByAvailabilityId(@Param("availabilityId") UUID availabilityId);
    
    @Query("SELECT COUNT(a) FROM AppointmentSlot a WHERE a.availabilityId = :availabilityId AND a.status = 'BOOKED'")
    long countBookedSlotsByAvailabilityId(@Param("availabilityId") UUID availabilityId);
    
    @Query("SELECT a FROM AppointmentSlot a WHERE a.providerId = :providerId AND a.status = 'AVAILABLE' AND a.slotStartTime >= :startTime")
    List<AppointmentSlot> findAvailableSlotsByProviderAndDate(
        @Param("providerId") UUID providerId,
        @Param("startTime") LocalDateTime startTime
    );
    
    @Query("SELECT a FROM AppointmentSlot a WHERE a.bookingReference = :bookingReference")
    AppointmentSlot findByBookingReference(@Param("bookingReference") String bookingReference);
    
    boolean existsByBookingReference(String bookingReference);
} 