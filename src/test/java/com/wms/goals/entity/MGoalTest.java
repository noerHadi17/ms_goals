package com.wms.goals.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MGoal Entity Tests")
class MGoalTest {

    private MGoal goal;
    private UUID goalId;
    private UUID customerId;
    private UUID riskProfileId;

    @BeforeEach
    void setUp() {
        goalId = UUID.randomUUID();
        customerId = UUID.randomUUID();
        riskProfileId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Should create MGoal using builder")
    void testMGoalBuilder() {
        LocalDate targetDate = LocalDate.of(2030, 12, 31);
        OffsetDateTime createdAt = OffsetDateTime.now();

        goal = MGoal.builder()
                .goalId(goalId)
                .customerId(customerId)
                .goalType("RETIREMENT")
                .targetAmount(new BigDecimal("1000000"))
                .targetDate(targetDate)
                .riskProfileId(riskProfileId)
                .goalName("Retirement Fund")
                .createdAt(createdAt)
                .build();

        assertNotNull(goal);
        assertEquals(goalId, goal.getGoalId());
        assertEquals(customerId, goal.getCustomerId());
        assertEquals("RETIREMENT", goal.getGoalType());
        assertEquals(new BigDecimal("1000000"), goal.getTargetAmount());
        assertEquals(targetDate, goal.getTargetDate());
        assertEquals(riskProfileId, goal.getRiskProfileId());
        assertEquals("Retirement Fund", goal.getGoalName());
        assertEquals(createdAt, goal.getCreatedAt());
    }

    @Test
    @DisplayName("Should create MGoal with no-args constructor")
    void testMGoalNoArgsConstructor() {
        goal = new MGoal();
        assertNotNull(goal);
        assertNull(goal.getGoalId());
        assertNull(goal.getCustomerId());
    }

    @Test
    @DisplayName("Should create MGoal with all-args constructor")
    void testMGoalAllArgsConstructor() {
        LocalDate targetDate = LocalDate.of(2030, 12, 31);
        OffsetDateTime createdAt = OffsetDateTime.now();

        goal = new MGoal(goalId, customerId, "EDUCATION", new BigDecimal("500000"),
                targetDate, riskProfileId, "Education Fund", createdAt);

        assertEquals(goalId, goal.getGoalId());
        assertEquals(customerId, goal.getCustomerId());
        assertEquals("EDUCATION", goal.getGoalType());
        assertEquals(new BigDecimal("500000"), goal.getTargetAmount());
    }

    @Test
    @DisplayName("Should auto-generate UUID on prePersist when goalId is null")
    void testPrePersistGeneratesUUID() {
        goal = new MGoal();
        assertNull(goal.getGoalId());
        assertNull(goal.getCreatedAt());

        goal.prePersist();

        assertNotNull(goal.getGoalId());
        assertNotNull(goal.getCreatedAt());
    }

    @Test
    @DisplayName("Should not override existing goalId on prePersist")
    void testPrePersistDoesNotOverrideExistingUUID() {
        goal = new MGoal();
        goal.setGoalId(goalId);
        goal.setCreatedAt(OffsetDateTime.now().minusDays(1));

        OffsetDateTime originalCreatedAt = goal.getCreatedAt();
        goal.prePersist();

        assertEquals(goalId, goal.getGoalId());
        assertEquals(originalCreatedAt, goal.getCreatedAt());
    }

    @Test
    @DisplayName("Should update goal fields")
    void testUpdateGoalFields() {
        goal = MGoal.builder()
                .goalId(goalId)
                .customerId(customerId)
                .goalType("OTHER")
                .targetAmount(new BigDecimal("100000"))
                .build();

        goal.setTargetAmount(new BigDecimal("200000"));
        goal.setGoalName("Updated Goal");

        assertEquals(new BigDecimal("200000"), goal.getTargetAmount());
        assertEquals("Updated Goal", goal.getGoalName());
    }

    @Test
    @DisplayName("Should handle different goal types")
    void testDifferentGoalTypes() {
        String[] goalTypes = {"RETIREMENT", "EDUCATION", "HOUSE", "VACATION", "OTHER"};

        for (String type : goalTypes) {
            MGoal testGoal = MGoal.builder()
                    .goalType(type)
                    .build();
            assertEquals(type, testGoal.getGoalType());
        }
    }

    @Test
    @DisplayName("Should test equals and hashCode")
    void testEqualsAndHashCode() {
        MGoal goal1 = MGoal.builder()
                .goalId(goalId)
                .customerId(customerId)
                .goalType("RETIREMENT")
                .build();

        MGoal goal2 = MGoal.builder()
                .goalId(goalId)
                .customerId(customerId)
                .goalType("RETIREMENT")
                .build();

        assertEquals(goal1, goal2);
        assertEquals(goal1.hashCode(), goal2.hashCode());
    }

    @Test
    @DisplayName("Should handle large target amounts")
    void testLargeTargetAmounts() {
        BigDecimal largeAmount = new BigDecimal("999999999999.99");
        goal = MGoal.builder()
                .targetAmount(largeAmount)
                .build();

        assertEquals(largeAmount, goal.getTargetAmount());
    }
}
