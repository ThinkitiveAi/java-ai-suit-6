package com.healthfirst.repository;

import com.healthfirst.entity.Availability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface AvailabilityRepository extends JpaRepository<Availability, UUID> {
    
    List<Availability> findByProviderIdAndDateBetweenOrderByDateAscStartTimeAsc(
        UUID providerId, LocalDate startDate, LocalDate endDate);
    
    List<Availability> findByProviderIdAndDateOrderByStartTimeAsc(UUID providerId, LocalDate date);
    
    List<Availability> findByProviderIdAndStatusOrderByDateAscStartTimeAsc(UUID providerId, Availability.AvailabilityStatus status);
    
    @Query("SELECT a FROM Availability a WHERE a.providerId = :providerId AND a.date BETWEEN :startDate AND :endDate AND a.status = :status")
    List<Availability> findByProviderIdAndDateRangeAndStatus(
        @Param("providerId") UUID providerId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("status") Availability.AvailabilityStatus status
    );
    
    @Query("SELECT a FROM Availability a WHERE a.providerId = :providerId AND a.date = :date AND a.startTime = :startTime AND a.endTime = :endTime")
    List<Availability> findByProviderIdAndDateTimeRange(
        @Param("providerId") UUID providerId,
        @Param("date") LocalDate date,
        @Param("startTime") java.time.LocalTime startTime,
        @Param("endTime") java.time.LocalTime endTime
    );
    
    @Query("SELECT a FROM Availability a WHERE a.providerId = :providerId AND a.date = :date AND " +
           "((a.startTime <= :startTime AND a.endTime > :startTime) OR " +
           "(a.startTime < :endTime AND a.endTime >= :endTime) OR " +
           "(a.startTime >= :startTime AND a.endTime <= :endTime))")
    List<Availability> findOverlappingAvailability(
        @Param("providerId") UUID providerId,
        @Param("date") LocalDate date,
        @Param("startTime") java.time.LocalTime startTime,
        @Param("endTime") java.time.LocalTime endTime
    );
    
    @Query("SELECT a FROM Availability a WHERE a.appointmentType = :appointmentType AND a.status = 'AVAILABLE' AND a.date >= :startDate")
    List<Availability> findAvailableByAppointmentTypeAndDate(
        @Param("appointmentType") Availability.AppointmentType appointmentType,
        @Param("startDate") LocalDate startDate
    );
} 