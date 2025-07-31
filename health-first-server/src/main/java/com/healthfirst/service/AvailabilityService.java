package com.healthfirst.service;

import com.healthfirst.dto.AvailabilityRequest;
import com.healthfirst.dto.AvailabilityResponse;
import com.healthfirst.dto.AvailabilitySearchRequest;
import com.healthfirst.dto.AvailabilitySearchResponse;
import com.healthfirst.entity.Availability;
import com.healthfirst.entity.AppointmentSlot;
import com.healthfirst.entity.Provider;
import com.healthfirst.repository.AvailabilityRepository;
import com.healthfirst.repository.AppointmentSlotRepository;
import com.healthfirst.repository.ProviderRepository;
import com.healthfirst.util.TimezoneUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AvailabilityService {

    private final AvailabilityRepository availabilityRepository;
    private final AppointmentSlotRepository appointmentSlotRepository;
    private final ProviderRepository providerRepository;
    private final TimezoneUtil timezoneUtil;

    @Transactional
    public AvailabilityResponse createAvailability(UUID providerId, AvailabilityRequest request) {
        log.info("Creating availability for provider: {}, date: {}", providerId, request.getDate());
        
        // Validate provider exists
        if (!providerRepository.existsById(providerId)) {
            throw new IllegalArgumentException("Provider not found: " + providerId);
        }

        // Check for overlapping availability
        List<Availability> overlappingAvailability = availabilityRepository.findOverlappingAvailability(
            providerId, request.getDate(), request.getStartTime(), request.getEndTime());
        
        if (!overlappingAvailability.isEmpty()) {
            throw new IllegalStateException("Time slot conflicts with existing availability");
        }

        // Create availability
        Availability availability = new Availability();
        availability.setProviderId(providerId);
        availability.setDate(request.getDate());
        availability.setStartTime(request.getStartTime());
        availability.setEndTime(request.getEndTime());
        availability.setTimezone(request.getTimezone());
        availability.setSlotDuration(request.getSlotDuration());
        availability.setBreakDuration(request.getBreakDuration());
        availability.setIsRecurring(request.getIsRecurring());
        availability.setRecurrencePattern(request.getRecurrencePattern());
        availability.setRecurrenceEndDate(request.getRecurrenceEndDate());
        availability.setMaxAppointmentsPerSlot(request.getMaxAppointmentsPerSlot());
        availability.setAppointmentType(request.getAppointmentType());
        availability.setNotes(request.getNotes());
        availability.setSpecialRequirements(request.getSpecialRequirements());

        // Set location
        if (request.getLocation() != null) {
            Availability.Location location = new Availability.Location();
            location.setType(request.getLocation().getType());
            location.setAddress(request.getLocation().getAddress());
            location.setRoomNumber(request.getLocation().getRoomNumber());
            availability.setLocation(location);
        }

        // Set pricing
        if (request.getPricing() != null) {
            Availability.Pricing pricing = new Availability.Pricing();
            pricing.setBaseFee(request.getPricing().getBaseFee());
            pricing.setInsuranceAccepted(request.getPricing().getInsuranceAccepted());
            pricing.setCurrency(request.getPricing().getCurrency());
            availability.setPricing(pricing);
        }

        // Save availability
        Availability savedAvailability = availabilityRepository.save(availability);
        
        // Generate appointment slots
        List<AppointmentSlot> slots = generateAppointmentSlots(savedAvailability);
        appointmentSlotRepository.saveAll(slots);

        log.info("Created availability with {} slots for provider: {}", slots.size(), providerId);

        return createSuccessResponse(savedAvailability, slots.size());
    }

    @Transactional(readOnly = true)
    public AvailabilitySearchResponse getProviderAvailability(UUID providerId, LocalDate startDate, LocalDate endDate, 
                                                          Availability.AvailabilityStatus status, String timezone) {
        log.info("Getting availability for provider: {}, date range: {} to {}", providerId, startDate, endDate);
        
        List<Availability> availabilityList;
        if (status != null) {
            availabilityList = availabilityRepository.findByProviderIdAndDateRangeAndStatus(providerId, startDate, endDate, status);
        } else {
            availabilityList = availabilityRepository.findByProviderIdAndDateBetweenOrderByDateAscStartTimeAsc(providerId, startDate, endDate);
        }

        // Group by date
        Map<LocalDate, List<Availability>> availabilityByDate = availabilityList.stream()
            .collect(Collectors.groupingBy(Availability::getDate));

        // Create response
        AvailabilitySearchResponse response = new AvailabilitySearchResponse();
        response.setSuccess(true);
        response.setMessage("Availability retrieved successfully");
        response.setTimestamp(java.time.LocalDateTime.now());

        AvailabilitySearchResponse.SearchData searchData = new AvailabilitySearchResponse.SearchData();
        searchData.setTotalResults(availabilityList.size());

        List<AvailabilitySearchResponse.SearchResult> results = new ArrayList<>();
        
        for (Map.Entry<LocalDate, List<Availability>> entry : availabilityByDate.entrySet()) {
            AvailabilitySearchResponse.SearchResult result = new AvailabilitySearchResponse.SearchResult();
            
            // Get provider info
            Optional<Provider> providerOpt = providerRepository.findById(providerId);
            if (providerOpt.isPresent()) {
                Provider provider = providerOpt.get();
                AvailabilitySearchResponse.ProviderInfo providerInfo = new AvailabilitySearchResponse.ProviderInfo();
                providerInfo.setId(provider.getId().toString());
                providerInfo.setName(provider.getFirstName() + " " + provider.getLastName());
                providerInfo.setSpecialization(provider.getSpecialization());
                providerInfo.setYearsOfExperience(provider.getYearsOfExperience());
                providerInfo.setClinicAddress(provider.getClinicAddress().getStreet() + ", " + 
                                           provider.getClinicAddress().getCity() + ", " + 
                                           provider.getClinicAddress().getState());
                result.setProvider(providerInfo);
            }

            // Create available slots
            List<AvailabilitySearchResponse.AvailableSlot> availableSlots = new ArrayList<>();
            for (Availability availability : entry.getValue()) {
                List<AppointmentSlot> slots = appointmentSlotRepository.findAvailableSlotsByAvailabilityId(availability.getId());
                
                for (AppointmentSlot slot : slots) {
                    AvailabilitySearchResponse.AvailableSlot availableSlot = new AvailabilitySearchResponse.AvailableSlot();
                    availableSlot.setSlotId(slot.getId().toString());
                    availableSlot.setDate(availability.getDate());
                    availableSlot.setStartTime(slot.getSlotStartTime().toLocalTime());
                    availableSlot.setEndTime(slot.getSlotEndTime().toLocalTime());
                    availableSlot.setAppointmentType(availability.getAppointmentType());
                    
                    if (availability.getLocation() != null) {
                        AvailabilitySearchResponse.LocationInfo locationInfo = new AvailabilitySearchResponse.LocationInfo();
                        locationInfo.setType(availability.getLocation().getType());
                        locationInfo.setAddress(availability.getLocation().getAddress());
                        locationInfo.setRoomNumber(availability.getLocation().getRoomNumber());
                        availableSlot.setLocation(locationInfo);
                    }
                    
                    if (availability.getPricing() != null) {
                        AvailabilitySearchResponse.PricingInfo pricingInfo = new AvailabilitySearchResponse.PricingInfo();
                        pricingInfo.setBaseFee(availability.getPricing().getBaseFee());
                        pricingInfo.setInsuranceAccepted(availability.getPricing().getInsuranceAccepted());
                        pricingInfo.setCurrency(availability.getPricing().getCurrency());
                        availableSlot.setPricing(pricingInfo);
                    }
                    
                    availableSlot.setSpecialRequirements(availability.getSpecialRequirements());
                    availableSlots.add(availableSlot);
                }
            }
            
            result.setAvailableSlots(availableSlots);
            results.add(result);
        }
        
        searchData.setResults(results);
        response.setData(searchData);
        
        return response;
    }

    @Transactional
    public AvailabilityResponse updateAvailabilitySlot(UUID slotId, AvailabilityRequest request) {
        log.info("Updating availability slot: {}", slotId);
        
        Optional<AppointmentSlot> slotOpt = appointmentSlotRepository.findById(slotId);
        if (slotOpt.isEmpty()) {
            throw new IllegalArgumentException("Appointment slot not found: " + slotId);
        }
        
        AppointmentSlot slot = slotOpt.get();
        
        // Check if slot is already booked
        if (slot.getStatus() == Availability.AvailabilityStatus.BOOKED) {
            throw new IllegalStateException("Cannot update booked slot");
        }
        
        // Update slot times if provided
        if (request.getStartTime() != null && request.getEndTime() != null) {
            LocalDateTime newStartTime = timezoneUtil.convertToUtc(slot.getSlotStartTime().toLocalDate(), 
                                                                 request.getStartTime(), request.getTimezone());
            LocalDateTime newEndTime = timezoneUtil.convertToUtc(slot.getSlotStartTime().toLocalDate(), 
                                                               request.getEndTime(), request.getTimezone());
            
            // Check for conflicts
            List<AppointmentSlot> conflictingSlots = appointmentSlotRepository.findByProviderIdAndTimeRange(
                slot.getProviderId(), newStartTime, newEndTime);
            
            if (!conflictingSlots.isEmpty() && !conflictingSlots.get(0).getId().equals(slotId)) {
                throw new IllegalStateException("Time slot conflicts with existing appointment");
            }
            
            slot.setSlotStartTime(newStartTime);
            slot.setSlotEndTime(newEndTime);
        }
        
        // Update status if provided
        if (request.getStatus() != null) {
            slot.setStatus(request.getStatus());
        }
        
        appointmentSlotRepository.save(slot);
        
        log.info("Updated availability slot: {}", slotId);
        
        return new AvailabilityResponse(true, "Slot updated successfully", null, java.time.LocalDateTime.now());
    }

    @Transactional
    public AvailabilityResponse deleteAvailabilitySlot(UUID slotId, Boolean deleteRecurring, String reason) {
        log.info("Deleting availability slot: {}, deleteRecurring: {}, reason: {}", slotId, deleteRecurring, reason);
        
        Optional<AppointmentSlot> slotOpt = appointmentSlotRepository.findById(slotId);
        if (slotOpt.isEmpty()) {
            throw new IllegalArgumentException("Appointment slot not found: " + slotId);
        }
        
        AppointmentSlot slot = slotOpt.get();
        
        // Check if slot is booked
        if (slot.getStatus() == Availability.AvailabilityStatus.BOOKED) {
            throw new IllegalStateException("Cannot delete booked slot");
        }
        
        if (Boolean.TRUE.equals(deleteRecurring)) {
            // Delete all slots from the same availability
            List<AppointmentSlot> slotsToDelete = appointmentSlotRepository.findByAvailabilityIdOrderBySlotStartTimeAsc(slot.getAvailabilityId());
            appointmentSlotRepository.deleteAll(slotsToDelete);
            log.info("Deleted {} recurring slots", slotsToDelete.size());
        } else {
            // Delete only this slot
            appointmentSlotRepository.delete(slot);
            log.info("Deleted single slot: {}", slotId);
        }
        
        return new AvailabilityResponse(true, "Slot(s) deleted successfully", null, java.time.LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public AvailabilitySearchResponse searchAvailability(AvailabilitySearchRequest request) {
        log.info("Searching availability with criteria: {}", request);
        
        // Build search criteria
        AvailabilitySearchResponse.SearchCriteria searchCriteria = new AvailabilitySearchResponse.SearchCriteria();
        searchCriteria.setDate(request.getDate());
        searchCriteria.setSpecialization(request.getSpecialization());
        searchCriteria.setLocation(request.getLocation());
        searchCriteria.setAppointmentType(request.getAppointmentType());
        searchCriteria.setInsuranceAccepted(request.getInsuranceAccepted());
        searchCriteria.setMaxPrice(request.getMaxPrice());
        searchCriteria.setTimezone(request.getTimezone());
        
        // Find available slots based on criteria
        List<AppointmentSlot> availableSlots = findAvailableSlotsByCriteria(request);
        
        // Group by provider
        Map<UUID, List<AppointmentSlot>> slotsByProvider = availableSlots.stream()
            .collect(Collectors.groupingBy(AppointmentSlot::getProviderId));
        
        List<AvailabilitySearchResponse.SearchResult> results = new ArrayList<>();
        
        for (Map.Entry<UUID, List<AppointmentSlot>> entry : slotsByProvider.entrySet()) {
            UUID providerId = entry.getKey();
            List<AppointmentSlot> providerSlots = entry.getValue();
            
            Optional<Provider> providerOpt = providerRepository.findById(providerId);
            if (providerOpt.isPresent()) {
                Provider provider = providerOpt.get();
                
                AvailabilitySearchResponse.SearchResult result = new AvailabilitySearchResponse.SearchResult();
                
                // Set provider info
                AvailabilitySearchResponse.ProviderInfo providerInfo = new AvailabilitySearchResponse.ProviderInfo();
                providerInfo.setId(provider.getId().toString());
                providerInfo.setName(provider.getFirstName() + " " + provider.getLastName());
                providerInfo.setSpecialization(provider.getSpecialization());
                providerInfo.setYearsOfExperience(provider.getYearsOfExperience());
                providerInfo.setClinicAddress(provider.getClinicAddress().getStreet() + ", " + 
                                           provider.getClinicAddress().getCity() + ", " + 
                                           provider.getClinicAddress().getState());
                result.setProvider(providerInfo);
                
                // Set available slots
                List<AvailabilitySearchResponse.AvailableSlot> availableSlotList = new ArrayList<>();
                for (AppointmentSlot slot : providerSlots) {
                    AvailabilitySearchResponse.AvailableSlot availableSlot = new AvailabilitySearchResponse.AvailableSlot();
                    availableSlot.setSlotId(slot.getId().toString());
                    availableSlot.setDate(slot.getSlotStartTime().toLocalDate());
                    availableSlot.setStartTime(slot.getSlotStartTime().toLocalTime());
                    availableSlot.setEndTime(slot.getSlotEndTime().toLocalTime());
                    availableSlot.setAppointmentType(slot.getAppointmentType());
                    availableSlotList.add(availableSlot);
                }
                result.setAvailableSlots(availableSlotList);
                results.add(result);
            }
        }
        
        AvailabilitySearchResponse response = new AvailabilitySearchResponse();
        response.setSuccess(true);
        response.setMessage("Search completed successfully");
        response.setTimestamp(java.time.LocalDateTime.now());
        
        AvailabilitySearchResponse.SearchData searchData = new AvailabilitySearchResponse.SearchData();
        searchData.setSearchCriteria(searchCriteria);
        searchData.setTotalResults(availableSlots.size());
        searchData.setResults(results);
        response.setData(searchData);
        
        return response;
    }

    private List<AppointmentSlot> generateAppointmentSlots(Availability availability) {
        List<AppointmentSlot> slots = new ArrayList<>();
        
        // Generate time slots
        List<TimezoneUtil.TimeSlot> timeSlots = timezoneUtil.generateTimeSlots(
            availability.getStartTime(), availability.getEndTime(), availability.getSlotDuration());
        
        LocalDate currentDate = availability.getDate();
        LocalDate endDate = availability.getIsRecurring() && availability.getRecurrenceEndDate() != null 
            ? availability.getRecurrenceEndDate() : availability.getDate();
        
        while (!currentDate.isAfter(endDate)) {
            for (TimezoneUtil.TimeSlot timeSlot : timeSlots) {
                // Convert to UTC for storage
                LocalDateTime slotStartTime = timezoneUtil.convertToUtc(currentDate, timeSlot.getStartTime(), availability.getTimezone());
                LocalDateTime slotEndTime = timezoneUtil.convertToUtc(currentDate, timeSlot.getEndTime(), availability.getTimezone());
                
                AppointmentSlot slot = new AppointmentSlot();
                slot.setAvailabilityId(availability.getId());
                slot.setProviderId(availability.getProviderId());
                slot.setSlotStartTime(slotStartTime);
                slot.setSlotEndTime(slotEndTime);
                slot.setStatus(Availability.AvailabilityStatus.AVAILABLE);
                slot.setAppointmentType(availability.getAppointmentType());
                
                slots.add(slot);
            }
            
            // Calculate next date based on recurrence pattern
            if (availability.getIsRecurring() && !currentDate.equals(endDate)) {
                switch (availability.getRecurrencePattern()) {
                    case DAILY:
                        currentDate = currentDate.plusDays(1);
                        break;
                    case WEEKLY:
                        currentDate = currentDate.plusWeeks(1);
                        break;
                    case MONTHLY:
                        currentDate = currentDate.plusMonths(1);
                        break;
                    default:
                        break;
                }
            } else {
                break;
            }
        }
        
        return slots;
    }

    private List<AppointmentSlot> findAvailableSlotsByCriteria(AvailabilitySearchRequest request) {
        // This is a simplified implementation - in a real application, you would use
        // a more sophisticated query with proper filtering
        List<AppointmentSlot> allAvailableSlots = appointmentSlotRepository.findByProviderIdAndStatusOrderBySlotStartTimeAsc(
            UUID.randomUUID(), Availability.AvailabilityStatus.AVAILABLE);
        
        return allAvailableSlots.stream()
            .filter(slot -> {
                // Filter by date range
                if (request.getStartDate() != null && slot.getSlotStartTime().toLocalDate().isBefore(request.getStartDate())) {
                    return false;
                }
                if (request.getEndDate() != null && slot.getSlotStartTime().toLocalDate().isAfter(request.getEndDate())) {
                    return false;
                }
                if (request.getDate() != null && !slot.getSlotStartTime().toLocalDate().equals(request.getDate())) {
                    return false;
                }
                return true;
            })
            .collect(Collectors.toList());
    }

    private AvailabilityResponse createSuccessResponse(Availability availability, int slotsCreated) {
        AvailabilityResponse.AvailabilityData data = new AvailabilityResponse.AvailabilityData();
        data.setAvailabilityId(availability.getId().toString());
        data.setSlotsCreated(slotsCreated);
        
        AvailabilityResponse.DateRange dateRange = new AvailabilityResponse.DateRange();
        dateRange.setStart(availability.getDate());
        dateRange.setEnd(availability.getIsRecurring() && availability.getRecurrenceEndDate() != null 
            ? availability.getRecurrenceEndDate() : availability.getDate());
        data.setDateRange(dateRange);
        
        data.setTotalAppointmentsAvailable(slotsCreated * availability.getMaxAppointmentsPerSlot());
        
        return new AvailabilityResponse(
            true,
            "Availability slots created successfully",
            data,
            java.time.LocalDateTime.now()
        );
    }
} 