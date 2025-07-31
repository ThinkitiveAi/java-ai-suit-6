package com.healthfirst.repository;

import com.healthfirst.entity.Provider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProviderRepository extends JpaRepository<Provider, UUID> {
    
    Optional<Provider> findByEmail(String email);
    
    Optional<Provider> findByPhoneNumber(String phoneNumber);
    
    Optional<Provider> findByLicenseNumber(String licenseNumber);
    
    boolean existsByEmail(String email);
    
    boolean existsByPhoneNumber(String phoneNumber);
    
    boolean existsByLicenseNumber(String licenseNumber);
    
    @Query("SELECT p FROM Provider p WHERE p.email = :email OR p.phoneNumber = :phoneNumber OR p.licenseNumber = :licenseNumber")
    Optional<Provider> findByEmailOrPhoneNumberOrLicenseNumber(
        @Param("email") String email,
        @Param("phoneNumber") String phoneNumber,
        @Param("licenseNumber") String licenseNumber
    );
} 