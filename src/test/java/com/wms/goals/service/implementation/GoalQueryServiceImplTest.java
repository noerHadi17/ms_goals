package com.wms.goals.service.implementation;

import com.wms.goals.dto.response.GoalSummary;
import com.wms.goals.entity.MGoal;
import com.wms.goals.repository.GoalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GoalQueryServiceImpl Tests")
class GoalQueryServiceImplTest {

    @Mock
    private GoalRepository goalRepository;

    @InjectMocks
    private GoalQueryServiceImpl goalQueryService;

    private UUID customerId;
    private UUID goalId;
    private UUID riskProfileId;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();
        goalId = UUID.randomUUID();
        riskProfileId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Should list all goals for customer")
    void testListGoals() {
        MGoal goal1 = MGoal.builder()
                .goalId(UUID.randomUUID())
                .customerId(customerId)
                .goalType("RETIREMENT")
                .goalName("Retirement Fund")
                .targetAmount(new BigDecimal("1000000"))
                .targetDate(LocalDate.of(2030, 12, 31))
                .riskProfileId(riskProfileId)
                .createdAt(OffsetDateTime.now().minusDays(2))
                .build();

        MGoal goal2 = MGoal.builder()
                .goalId(UUID.randomUUID())
                .customerId(customerId)
                .goalType("EDUCATION")
                .goalName("Education Fund")
                .targetAmount(new BigDecimal("500000"))
                .targetDate(LocalDate.of(2028, 12, 31))
                .riskProfileId(riskProfileId)
                .createdAt(OffsetDateTime.now().minusDays(1))
                .build();

        when(goalRepository.findAllByCustomerIdOrderByCreatedAtDesc(customerId))
                .thenReturn(Arrays.asList(goal2, goal1));

        List<GoalSummary> result = goalQueryService.list(customerId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Education Fund", result.get(0).getGoalName());
        assertEquals("Retirement Fund", result.get(1).getGoalName());
        verify(goalRepository, times(1)).findAllByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    @Test
    @DisplayName("Should return empty list when no goals found")
    void testListGoalsEmpty() {
        when(goalRepository.findAllByCustomerIdOrderByCreatedAtDesc(customerId))
                .thenReturn(Arrays.asList());

        List<GoalSummary> result = goalQueryService.list(customerId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(goalRepository, times(1)).findAllByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    @Test
    @DisplayName("Should get goal by ID successfully")
    void testGetGoal() {
        MGoal goal = MGoal.builder()
                .goalId(goalId)
                .customerId(customerId)
                .goalType("RETIREMENT")
                .goalName("Retirement Fund")
                .targetAmount(new BigDecimal("1000000"))
                .targetDate(LocalDate.of(2030, 12, 31))
                .riskProfileId(riskProfileId)
                .createdAt(OffsetDateTime.now())
                .build();

        when(goalRepository.findById(goalId)).thenReturn(Optional.of(goal));

        GoalSummary result = goalQueryService.get(customerId, goalId);

        assertNotNull(result);
        assertEquals(goalId, result.getGoalId());
        assertEquals("RETIREMENT", result.getGoalType());
        assertEquals("Retirement Fund", result.getGoalName());
        assertEquals(new BigDecimal("1000000"), result.getTargetAmount());
        assertEquals(LocalDate.of(2030, 12, 31), result.getTargetDate());
        assertEquals(riskProfileId, result.getRiskProfileId());
        verify(goalRepository, times(1)).findById(goalId);
    }

    @Test
    @DisplayName("Should throw exception when goal not found")
    void testGetGoalNotFound() {
        when(goalRepository.findById(goalId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> goalQueryService.get(customerId, goalId)
        );

        assertEquals("GOAL_NOT_FOUND", exception.getMessage());
        verify(goalRepository, times(1)).findById(goalId);
    }

    @Test
    @DisplayName("Should throw exception when customer ID does not match")
    void testGetGoalUnauthorized() {
        UUID differentCustomerId = UUID.randomUUID();

        MGoal goal = MGoal.builder()
                .goalId(goalId)
                .customerId(differentCustomerId)
                .goalType("RETIREMENT")
                .goalName("Retirement Fund")
                .targetAmount(new BigDecimal("1000000"))
                .targetDate(LocalDate.of(2030, 12, 31))
                .riskProfileId(riskProfileId)
                .createdAt(OffsetDateTime.now())
                .build();

        when(goalRepository.findById(goalId)).thenReturn(Optional.of(goal));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> goalQueryService.get(customerId, goalId)
        );

        assertEquals("AUTH_INVALID_CREDENTIALS", exception.getMessage());
        verify(goalRepository, times(1)).findById(goalId);
    }

    @Test
    @DisplayName("Should map all goal fields correctly")
    void testGoalMappingComplete() {
        LocalDate targetDate = LocalDate.of(2035, 6, 15);
        OffsetDateTime createdAt = OffsetDateTime.now();

        MGoal goal = MGoal.builder()
                .goalId(goalId)
                .customerId(customerId)
                .goalType("HOUSE")
                .goalName("Dream House")
                .targetAmount(new BigDecimal("2500000"))
                .targetDate(targetDate)
                .riskProfileId(riskProfileId)
                .createdAt(createdAt)
                .build();

        when(goalRepository.findById(goalId)).thenReturn(Optional.of(goal));

        GoalSummary result = goalQueryService.get(customerId, goalId);

        assertAll("Goal Summary Fields",
                () -> assertEquals(goalId, result.getGoalId()),
                () -> assertEquals("HOUSE", result.getGoalType()),
                () -> assertEquals("Dream House", result.getGoalName()),
                () -> assertEquals(new BigDecimal("2500000"), result.getTargetAmount()),
                () -> assertEquals(targetDate, result.getTargetDate()),
                () -> assertEquals(riskProfileId, result.getRiskProfileId()),
                () -> assertEquals(createdAt, result.getCreatedAt())
        );
    }

    @Test
    @DisplayName("Should handle multiple goals with different types")
    void testListGoalsMultipleTypes() {
        MGoal retirementGoal = MGoal.builder()
                .goalId(UUID.randomUUID())
                .customerId(customerId)
                .goalType("RETIREMENT")
                .goalName("Retirement")
                .targetAmount(new BigDecimal("1000000"))
                .targetDate(LocalDate.of(2030, 12, 31))
                .createdAt(OffsetDateTime.now())
                .build();

        MGoal educationGoal = MGoal.builder()
                .goalId(UUID.randomUUID())
                .customerId(customerId)
                .goalType("EDUCATION")
                .goalName("Education")
                .targetAmount(new BigDecimal("500000"))
                .targetDate(LocalDate.of(2028, 12, 31))
                .createdAt(OffsetDateTime.now())
                .build();

        MGoal houseGoal = MGoal.builder()
                .goalId(UUID.randomUUID())
                .customerId(customerId)
                .goalType("HOUSE")
                .goalName("House")
                .targetAmount(new BigDecimal("2000000"))
                .targetDate(LocalDate.of(2035, 12, 31))
                .createdAt(OffsetDateTime.now())
                .build();

        when(goalRepository.findAllByCustomerIdOrderByCreatedAtDesc(customerId))
                .thenReturn(Arrays.asList(houseGoal, educationGoal, retirementGoal));

        List<GoalSummary> result = goalQueryService.list(customerId);

        assertEquals(3, result.size());
        assertTrue(result.stream().anyMatch(g -> g.getGoalType().equals("RETIREMENT")));
        assertTrue(result.stream().anyMatch(g -> g.getGoalType().equals("EDUCATION")));
        assertTrue(result.stream().anyMatch(g -> g.getGoalType().equals("HOUSE")));
    }
}
