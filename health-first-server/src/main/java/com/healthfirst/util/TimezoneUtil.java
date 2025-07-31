package com.healthfirst.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.TimeZone;

@Component
@Slf4j
public class TimezoneUtil {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * Convert local time to UTC
     */
    public LocalDateTime convertToUtc(LocalDate date, LocalTime time, String timezone) {
        try {
            ZoneId zoneId = ZoneId.of(timezone);
            LocalDateTime localDateTime = LocalDateTime.of(date, time);
            ZonedDateTime zonedDateTime = localDateTime.atZone(zoneId);
            return zonedDateTime.toInstant().atZone(ZoneOffset.UTC).toLocalDateTime();
        } catch (Exception e) {
            log.error("Error converting to UTC: date={}, time={}, timezone={}", date, time, timezone, e);
            throw new IllegalArgumentException("Invalid timezone: " + timezone);
        }
    }

    /**
     * Convert UTC time to local timezone
     */
    public LocalDateTime convertFromUtc(LocalDateTime utcDateTime, String timezone) {
        try {
            ZoneId zoneId = ZoneId.of(timezone);
            ZonedDateTime utcZoned = utcDateTime.atZone(ZoneOffset.UTC);
            return utcZoned.withZoneSameInstant(zoneId).toLocalDateTime();
        } catch (Exception e) {
            log.error("Error converting from UTC: utcDateTime={}, timezone={}", utcDateTime, timezone, e);
            throw new IllegalArgumentException("Invalid timezone: " + timezone);
        }
    }

    /**
     * Get current time in specified timezone
     */
    public LocalDateTime getCurrentTimeInTimezone(String timezone) {
        try {
            ZoneId zoneId = ZoneId.of(timezone);
            return LocalDateTime.now(zoneId);
        } catch (Exception e) {
            log.error("Error getting current time in timezone: {}", timezone, e);
            throw new IllegalArgumentException("Invalid timezone: " + timezone);
        }
    }

    /**
     * Check if a timezone is valid
     */
    public boolean isValidTimezone(String timezone) {
        try {
            ZoneId.of(timezone);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get list of common timezones
     */
    public List<String> getCommonTimezones() {
        return List.of(
            "America/New_York",
            "America/Chicago", 
            "America/Denver",
            "America/Los_Angeles",
            "America/Phoenix",
            "America/Anchorage",
            "Pacific/Honolulu",
            "Europe/London",
            "Europe/Paris",
            "Europe/Berlin",
            "Asia/Tokyo",
            "Asia/Shanghai",
            "Australia/Sydney",
            "UTC"
        );
    }

    /**
     * Calculate duration between two times in minutes
     */
    public long calculateDurationMinutes(LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null) {
            return 0;
        }
        
        if (endTime.isBefore(startTime)) {
            // Handle overnight shifts
            return Duration.between(startTime, LocalTime.MAX).toMinutes() + 
                   Duration.between(LocalTime.MIN, endTime).toMinutes() + 1;
        }
        
        return Duration.between(startTime, endTime).toMinutes();
    }

    /**
     * Generate time slots based on start time, end time, and slot duration
     */
    public List<TimeSlot> generateTimeSlots(LocalTime startTime, LocalTime endTime, int slotDurationMinutes) {
        List<TimeSlot> slots = new java.util.ArrayList<>();
        
        if (startTime == null || endTime == null || slotDurationMinutes <= 0) {
            return slots;
        }
        
        LocalTime currentTime = startTime;
        while (currentTime.isBefore(endTime)) {
            LocalTime slotEndTime = currentTime.plusMinutes(slotDurationMinutes);
            if (slotEndTime.isAfter(endTime)) {
                break;
            }
            
            slots.add(new TimeSlot(currentTime, slotEndTime));
            currentTime = slotEndTime;
        }
        
        return slots;
    }

    /**
     * Check if two time ranges overlap
     */
    public boolean isTimeRangeOverlapping(LocalTime start1, LocalTime end1, LocalTime start2, LocalTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    /**
     * Format time for display
     */
    public String formatTime(LocalTime time) {
        return time != null ? time.format(TIME_FORMATTER) : "";
    }

    /**
     * Format date for display
     */
    public String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FORMATTER) : "";
    }

    /**
     * Parse time from string
     */
    public LocalTime parseTime(String timeString) {
        try {
            return LocalTime.parse(timeString, TIME_FORMATTER);
        } catch (Exception e) {
            log.error("Error parsing time: {}", timeString, e);
            throw new IllegalArgumentException("Invalid time format: " + timeString);
        }
    }

    /**
     * Parse date from string
     */
    public LocalDate parseDate(String dateString) {
        try {
            return LocalDate.parse(dateString, DATE_FORMATTER);
        } catch (Exception e) {
            log.error("Error parsing date: {}", dateString, e);
            throw new IllegalArgumentException("Invalid date format: " + dateString);
        }
    }

    /**
     * Check if daylight saving time is in effect for a timezone
     */
    public boolean isDaylightSavingTime(String timezone, LocalDate date) {
        try {
            ZoneId zoneId = ZoneId.of(timezone);
            ZoneRules rules = zoneId.getRules();
            LocalDateTime dateTime = date.atStartOfDay();
            return rules.isDaylightSavings(dateTime.toInstant(ZoneOffset.UTC));
        } catch (Exception e) {
            log.error("Error checking daylight saving time: timezone={}, date={}", timezone, date, e);
            return false;
        }
    }

    /**
     * Inner class to represent a time slot
     */
    public static class TimeSlot {
        private final LocalTime startTime;
        private final LocalTime endTime;

        public TimeSlot(LocalTime startTime, LocalTime endTime) {
            this.startTime = startTime;
            this.endTime = endTime;
        }

        public LocalTime getStartTime() {
            return startTime;
        }

        public LocalTime getEndTime() {
            return endTime;
        }

        @Override
        public String toString() {
            return startTime + " - " + endTime;
        }
    }
} 