package com.wms.goals.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MstRiskProfileRef Entity Tests")
class MstRiskProfileRefTest {

    private MstRiskProfileRef riskProfile;
    private UUID riskProfileId;

    @BeforeEach
    void setUp() {
        riskProfile = new MstRiskProfileRef();
        riskProfileId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Should create MstRiskProfileRef with all fields")
    void testRiskProfileCreation() {
        riskProfile.setRiskProfileId(riskProfileId);
        riskProfile.setProfileType("AGGRESSIVE");
        riskProfile.setScoreMin(80);
        riskProfile.setScoreMax(100);

        assertNotNull(riskProfile);
        assertEquals(riskProfileId, riskProfile.getRiskProfileId());
        assertEquals("AGGRESSIVE", riskProfile.getProfileType());
        assertEquals(80, riskProfile.getScoreMin());
        assertEquals(100, riskProfile.getScoreMax());
    }

    @Test
    @DisplayName("Should handle null values")
    void testRiskProfileWithNullValues() {
        assertNull(riskProfile.getRiskProfileId());
        assertNull(riskProfile.getProfileType());
        assertNull(riskProfile.getScoreMin());
        assertNull(riskProfile.getScoreMax());
    }

    @Test
    @DisplayName("Should handle different profile types")
    void testDifferentProfileTypes() {
        String[] profileTypes = {"CONSERVATIVE", "MODERATE", "AGGRESSIVE", "BALANCED"};

        for (String type : profileTypes) {
            riskProfile.setProfileType(type);
            assertEquals(type, riskProfile.getProfileType());
        }
    }

    @Test
    @DisplayName("Should handle score ranges")
    void testScoreRanges() {
        // Conservative
        riskProfile.setScoreMin(0);
        riskProfile.setScoreMax(30);
        assertEquals(0, riskProfile.getScoreMin());
        assertEquals(30, riskProfile.getScoreMax());
        assertTrue(riskProfile.getScoreMax() > riskProfile.getScoreMin());

        // Moderate
        riskProfile.setScoreMin(31);
        riskProfile.setScoreMax(60);
        assertEquals(31, riskProfile.getScoreMin());
        assertEquals(60, riskProfile.getScoreMax());

        // Aggressive
        riskProfile.setScoreMin(61);
        riskProfile.setScoreMax(100);
        assertEquals(61, riskProfile.getScoreMin());
        assertEquals(100, riskProfile.getScoreMax());
    }

    @Test
    @DisplayName("Should update risk profile fields")
    void testUpdateRiskProfileFields() {
        riskProfile.setProfileType("CONSERVATIVE");
        riskProfile.setScoreMin(0);
        riskProfile.setScoreMax(30);

        riskProfile.setProfileType("AGGRESSIVE");
        riskProfile.setScoreMin(70);
        riskProfile.setScoreMax(100);

        assertEquals("AGGRESSIVE", riskProfile.getProfileType());
        assertEquals(70, riskProfile.getScoreMin());
        assertEquals(100, riskProfile.getScoreMax());
    }

    @Test
    @DisplayName("Should test equals and hashCode")
    void testEqualsAndHashCode() {
        MstRiskProfileRef profile1 = new MstRiskProfileRef();
        profile1.setRiskProfileId(riskProfileId);
        profile1.setProfileType("MODERATE");

        MstRiskProfileRef profile2 = new MstRiskProfileRef();
        profile2.setRiskProfileId(riskProfileId);
        profile2.setProfileType("MODERATE");

        assertEquals(profile1, profile2);
        assertEquals(profile1.hashCode(), profile2.hashCode());
    }

    @Test
    @DisplayName("Should test toString method")
    void testToString() {
        riskProfile.setRiskProfileId(riskProfileId);
        riskProfile.setProfileType("MODERATE");

        String toString = riskProfile.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("MstRiskProfileRef"));
    }

    @Test
    @DisplayName("Should validate score range logic")
    void testScoreRangeValidation() {
        riskProfile.setScoreMin(20);
        riskProfile.setScoreMax(50);

        assertTrue(riskProfile.getScoreMax() >= riskProfile.getScoreMin());
        assertTrue(riskProfile.getScoreMin() >= 0);
        assertTrue(riskProfile.getScoreMax() <= 100);
    }
}
