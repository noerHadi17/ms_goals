package com.wms.goals.repository;

import com.wms.goals.entity.MGoal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@DisplayName("GoalRepository Tests")
class GoalRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private GoalRepository goalRepository;

    private UUID customerId;
    private UUID riskProfileId;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();
        riskProfileId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Should save and find goal by ID")
    void testSaveAndFindById() {
        MGoal goal = MGoal.builder()
                .goalId(UUID.randomUUID())
                .customerId(customerId)
                .goalType("RETIREMENT")
                .targetAmount(new BigDecimal("1000000"))
                .targetDate(LocalDate.of(2030, 12, 31))
                .riskProfileId(riskProfileId)
                .goalName("Retirement Fund")
                .createdAt(OffsetDateTime.now())
                .build();

        MGoal saved = goalRepository.save(goal);
        entityManager.flush();

        Optional<MGoal> found = goalRepository.findById(saved.getGoalId());

        assertTrue(found.isPresent());
        assertEquals("RETIREMENT", found.get().getGoalType());
        assertEquals("Retirement Fund", found.get().getGoalName());
        assertEquals(new BigDecimal("1000000"), found.get().getTargetAmount());
    }

    @Test
    @DisplayName("Should find all goals by customer ID")
    void testFindAllByCustomerId() {
        MGoal goal1 = MGoal.builder()
                .goalId(UUID.randomUUID())
                .customerId(customerId)
                .goalType("RETIREMENT")
                .goalName("Retirement")
                .targetAmount(new BigDecimal("1000000"))
                .targetDate(LocalDate.of(2030, 12, 31))
                .createdAt(OffsetDateTime.now())
                .build();

        MGoal goal2 = MGoal.builder()
                .goalId(UUID.randomUUID())
                .customerId(customerId)
                .goalType("EDUCATION")
                .goalName("Education")
                .targetAmount(new BigDecimal("500000"))
                .targetDate(LocalDate.of(2028, 12, 31))
                .createdAt(OffsetDateTime.now())
                .build();

        goalRepository.save(goal1);
        goalRepository.save(goal2);
        entityManager.flush();

        List<MGoal> goals = goalRepository.findAllByCustomerId(customerId);

        assertNotNull(goals);
        assertEquals(2, goals.size());
        assertTrue(goals.stream().allMatch(g -> g.getCustomerId().equals(customerId)));
    }

    @Test
    @DisplayName("Should find all goals by customer ID ordered by created date desc")
    void testFindAllByCustomerIdOrderByCreatedAtDesc() throws InterruptedException {
        OffsetDateTime now = OffsetDateTime.now();

        MGoal goal1 = MGoal.builder()
                .goalId(UUID.randomUUID())
                .customerId(customerId)
                .goalType("RETIREMENT")
                .goalName("First Goal")
                .targetAmount(new BigDecimal("1000000"))
                .targetDate(LocalDate.of(2030, 12, 31))
                .createdAt(now.minusDays(2))
                .build();

        MGoal goal2 = MGoal.builder()
                .goalId(UUID.randomUUID())
                .customerId(customerId)
                .goalType("EDUCATION")
                .goalName("Second Goal")
                .targetAmount(new BigDecimal("500000"))
                .targetDate(LocalDate.of(2028, 12, 31))
                .createdAt(now.minusDays(1))
                .build();

        MGoal goal3 = MGoal.builder()
                .goalId(UUID.randomUUID())
                .customerId(customerId)
                .goalType("HOUSE")
                .goalName("Third Goal")
                .targetAmount(new BigDecimal("2000000"))
                .targetDate(LocalDate.of(2035, 12, 31))
                .createdAt(now)
                .build();

        goalRepository.save(goal1);
        goalRepository.save(goal2);
        goalRepository.save(goal3);
        entityManager.flush();

        List<MGoal> goals = goalRepository.findAllByCustomerIdOrderByCreatedAtDesc(customerId);

        assertNotNull(goals);
        assertEquals(3, goals.size());
        assertEquals("Third Goal", goals.get(0).getGoalName());
        assertEquals("Second Goal", goals.get(1).getGoalName());
        assertEquals("First Goal", goals.get(2).getGoalName());
    }

    @Test
    @DisplayName("Should return empty list when no goals found for customer")
    void testFindAllByCustomerIdEmpty() {
        UUID nonExistentCustomerId = UUID.randomUUID();

        List<MGoal> goals = goalRepository.findAllByCustomerId(nonExistentCustomerId);

        assertNotNull(goals);
        assertTrue(goals.isEmpty());
    }

    @Test
    @DisplayName("Should update goal")
    void testUpdateGoal() {
        MGoal goal = MGoal.builder()
                .goalId(UUID.randomUUID())
                .customerId(customerId)
                .goalType("RETIREMENT")
                .targetAmount(new BigDecimal("1000000"))
                .targetDate(LocalDate.of(2030, 12, 31))
                .goalName("Old Name")
                .createdAt(OffsetDateTime.now())
                .build();

        MGoal saved = goalRepository.save(goal);
        entityManager.flush();

        saved.setGoalName("New Name");
        saved.setTargetAmount(new BigDecimal("2000000"));
        goalRepository.save(saved);
        entityManager.flush();

        Optional<MGoal> updated = goalRepository.findById(saved.getGoalId());

        assertTrue(updated.isPresent());
        assertEquals("New Name", updated.get().getGoalName());
        assertEquals(new BigDecimal("2000000"), updated.get().getTargetAmount());
    }

    @Test
    @DisplayName("Should delete goal")
    void testDeleteGoal() {
        MGoal goal = MGoal.builder()
                .goalId(UUID.randomUUID())
                .customerId(customerId)
                .goalType("RETIREMENT")
                .targetAmount(new BigDecimal("1000000"))
                .targetDate(LocalDate.of(2030, 12, 31))
                .createdAt(OffsetDateTime.now())
                .build();

        MGoal saved = goalRepository.save(goal);
        entityManager.flush();

        goalRepository.deleteById(saved.getGoalId());
        entityManager.flush();

        Optional<MGoal> deleted = goalRepository.findById(saved.getGoalId());

        assertFalse(deleted.isPresent());
    }

    @Test
    @DisplayName("Should handle prePersist lifecycle")
    void testPrePersistLifecycle() {
        MGoal goal = new MGoal();
        goal.setCustomerId(customerId);
        goal.setGoalType("RETIREMENT");
        goal.setTargetAmount(new BigDecimal("1000000"));
        goal.setTargetDate(LocalDate.of(2030, 12, 31));

        MGoal saved = goalRepository.save(goal);
        entityManager.flush();

        assertNotNull(saved.getGoalId());
        assertNotNull(saved.getCreatedAt());
    }
}
