package com.healthfirst.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JwtUtilTest {

    @InjectMocks
    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtUtil, "secret", "test-secret-key-very-long-and-secure-for-testing-purposes-only");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 3600000L); // 1 hour
        ReflectionTestUtils.setField(jwtUtil, "patientExpiration", 1800000L); // 30 minutes
    }

    @Test
    void generateToken_Success() {
        // Given
        String providerId = "123e4567-e89b-12d3-a456-426614174000";
        String email = "john.doe@example.com";
        String role = "PROVIDER";
        String specialization = "Cardiology";

        // When
        String token = jwtUtil.generateToken(providerId, email, role, specialization);

        // Then
        assertNotNull(token);
        assertTrue(token.length() > 0);
        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    void extractProviderId_Success() {
        // Given
        String providerId = "123e4567-e89b-12d3-a456-426614174000";
        String token = jwtUtil.generateToken(providerId, "john.doe@example.com", "PROVIDER", "Cardiology");

        // When
        String extractedProviderId = jwtUtil.extractProviderId(token);

        // Then
        assertEquals(providerId, extractedProviderId);
    }

    @Test
    void extractEmail_Success() {
        // Given
        String email = "john.doe@example.com";
        String token = jwtUtil.generateToken("123e4567-e89b-12d3-a456-426614174000", email, "PROVIDER", "Cardiology");

        // When
        String extractedEmail = jwtUtil.extractEmail(token);

        // Then
        assertEquals(email, extractedEmail);
    }

    @Test
    void extractRole_Success() {
        // Given
        String role = "PROVIDER";
        String token = jwtUtil.generateToken("123e4567-e89b-12d3-a456-426614174000", "john.doe@example.com", role, "Cardiology");

        // When
        String extractedRole = jwtUtil.extractRole(token);

        // Then
        assertEquals(role, extractedRole);
    }

    @Test
    void extractSpecialization_Success() {
        // Given
        String specialization = "Cardiology";
        String token = jwtUtil.generateToken("123e4567-e89b-12d3-a456-426614174000", "john.doe@example.com", "PROVIDER", specialization);

        // When
        String extractedSpecialization = jwtUtil.extractSpecialization(token);

        // Then
        assertEquals(specialization, extractedSpecialization);
    }

    @Test
    void extractExpiration_Success() {
        // Given
        String token = jwtUtil.generateToken("123e4567-e89b-12d3-a456-426614174000", "john.doe@example.com", "PROVIDER", "Cardiology");

        // When
        Date expiration = jwtUtil.extractExpiration(token);

        // Then
        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    void validateToken_ValidToken() {
        // Given
        String token = jwtUtil.generateToken("123e4567-e89b-12d3-a456-426614174000", "john.doe@example.com", "PROVIDER", "Cardiology");

        // When
        boolean isValid = jwtUtil.validateToken(token);

        // Then
        assertTrue(isValid);
    }

    @Test
    void validateToken_InvalidToken() {
        // Given
        String invalidToken = "invalid.token.here";

        // When
        boolean isValid = jwtUtil.validateToken(invalidToken);

        // Then
        assertFalse(isValid);
    }

    @Test
    void validateToken_NullToken() {
        // Given
        String nullToken = null;

        // When
        boolean isValid = jwtUtil.validateToken(nullToken);

        // Then
        assertFalse(isValid);
    }

    @Test
    void validateToken_EmptyToken() {
        // Given
        String emptyToken = "";

        // When
        boolean isValid = jwtUtil.validateToken(emptyToken);

        // Then
        assertFalse(isValid);
    }

    @Test
    void isTokenExpired_NotExpired() {
        // Given
        String token = jwtUtil.generateToken("123e4567-e89b-12d3-a456-426614174000", "john.doe@example.com", "PROVIDER", "Cardiology");

        // When
        boolean isExpired = jwtUtil.isTokenExpired(token);

        // Then
        assertFalse(isExpired);
    }

    @Test
    void getExpirationTime_Success() {
        // When
        long expirationTime = jwtUtil.getExpirationTime();

        // Then
        assertEquals(3600000L, expirationTime);
    }

    @Test
    void generateToken_WithDifferentPayloads() {
        // Given
        String providerId1 = "123e4567-e89b-12d3-a456-426614174000";
        String providerId2 = "987fcdeb-51a2-43d1-b789-987654321000";
        String email1 = "john.doe@example.com";
        String email2 = "jane.smith@example.com";
        String role1 = "PROVIDER";
        String role2 = "ADMIN";
        String specialization1 = "Cardiology";
        String specialization2 = "Neurology";

        // When
        String token1 = jwtUtil.generateToken(providerId1, email1, role1, specialization1);
        String token2 = jwtUtil.generateToken(providerId2, email2, role2, specialization2);

        // Then
        assertNotNull(token1);
        assertNotNull(token2);
        assertNotEquals(token1, token2);
        assertTrue(jwtUtil.validateToken(token1));
        assertTrue(jwtUtil.validateToken(token2));
        
        assertEquals(providerId1, jwtUtil.extractProviderId(token1));
        assertEquals(providerId2, jwtUtil.extractProviderId(token2));
        assertEquals(role1, jwtUtil.extractRole(token1));
        assertEquals(role2, jwtUtil.extractRole(token2));
        assertEquals(specialization1, jwtUtil.extractSpecialization(token1));
        assertEquals(specialization2, jwtUtil.extractSpecialization(token2));
    }

    @Test
    void generatePatientToken_Success() {
        // Given
        String patientId = "123e4567-e89b-12d3-a456-426614174000";
        String email = "jane.smith@example.com";
        String role = "PATIENT";

        // When
        String token = jwtUtil.generatePatientToken(patientId, email, role);

        // Then
        assertNotNull(token);
        assertTrue(token.length() > 0);
        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    void extractPatientId_Success() {
        // Given
        String patientId = "123e4567-e89b-12d3-a456-426614174000";
        String token = jwtUtil.generatePatientToken(patientId, "jane.smith@example.com", "PATIENT");

        // When
        String extractedPatientId = jwtUtil.extractPatientId(token);

        // Then
        assertEquals(patientId, extractedPatientId);
    }

    @Test
    void getPatientExpirationTime_Success() {
        // When
        long patientExpirationTime = jwtUtil.getPatientExpirationTime();

        // Then
        assertEquals(1800000L, patientExpirationTime);
    }

    @Test
    void generatePatientToken_WithDifferentPayloads() {
        // Given
        String patientId1 = "123e4567-e89b-12d3-a456-426614174000";
        String patientId2 = "987fcdeb-51a2-43d1-b789-987654321000";
        String email1 = "jane.smith@example.com";
        String email2 = "john.doe@example.com";
        String role1 = "PATIENT";
        String role2 = "PATIENT";

        // When
        String token1 = jwtUtil.generatePatientToken(patientId1, email1, role1);
        String token2 = jwtUtil.generatePatientToken(patientId2, email2, role2);

        // Then
        assertNotNull(token1);
        assertNotNull(token2);
        assertNotEquals(token1, token2);
        assertTrue(jwtUtil.validateToken(token1));
        assertTrue(jwtUtil.validateToken(token2));
        
        assertEquals(patientId1, jwtUtil.extractPatientId(token1));
        assertEquals(patientId2, jwtUtil.extractPatientId(token2));
        assertEquals(role1, jwtUtil.extractRole(token1));
        assertEquals(role2, jwtUtil.extractRole(token2));
    }
} 