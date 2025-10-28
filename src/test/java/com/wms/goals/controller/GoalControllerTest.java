package com.wms.goals.controller;

import com.wms.goals.dto.request.CreateOtherGoalRequest;
import com.wms.goals.dto.request.CreateRetirementGoalRequest;
import com.wms.goals.dto.request.EditOtherGoalRequest;
import com.wms.goals.dto.request.EditRetirementGoalRequest;
import com.wms.goals.dto.response.GoalOtherCreateResponse;
import com.wms.goals.dto.response.GoalSummary;
import com.wms.goals.dto.response.GoalTrackingItem;
import com.wms.goals.dto.response.RetirementCreateResponse;
import com.wms.goals.service.interfacing.GoalQueryService;
import com.wms.goals.service.interfacing.OtherGoalService;
import com.wms.goals.service.interfacing.RetirementGoalService;
import com.wms.goals.service.interfacing.TrackingService;
import com.wms.goals.web.ResponseWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GoalController Tests")
class GoalControllerTest {

    @Mock
    private OtherGoalService otherGoalService;

    @Mock
    private RetirementGoalService retirementGoalService;

    @Mock
    private GoalQueryService goalQueryService;

    @Mock
    private TrackingService trackingService;

    @Mock
    private MessageSource messageSource;

    @InjectMocks
    private GoalController goalController;

    private UUID customerId;
    private UUID goalId;
    private Locale locale;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();
        goalId = UUID.randomUUID();
        locale = Locale.getDefault();
        
        when(messageSource.getMessage(anyString(), any(), any(Locale.class)))
                .thenReturn("Success message");
    }

    @Test
    @DisplayName("Should create retirement goal successfully")
    void testCreateRetirementGoal() {
        CreateRetirementGoalRequest request = new CreateRetirementGoalRequest();
        request.setGoalType("RETIREMENT");
        request.setGoalName("My Retirement");
        request.setTargetAge(65);
        request.setMonthlyExpense(new BigDecimal("10000000"));
        request.setYearsAfterRetirement(20);

        RetirementCreateResponse responseData = RetirementCreateResponse.builder()
                .goalId(goalId)
                .goalType("RETIREMENT")
                .goalName("My Retirement")
                .targetAge(65)
                .targetAmountNeeded(new BigDecimal("5000000000"))
                .build();

        when(retirementGoalService.createRetirement(any(), eq(customerId)))
                .thenReturn(responseData);

        ResponseEntity<ResponseWrapper<RetirementCreateResponse>> response = 
                goalController.createdGoalRetirement(customerId, request, locale);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(goalId, response.getBody().getData().getGoalId());
        assertEquals("RETIREMENT", response.getBody().getData().getGoalType());
        assertEquals("My Retirement", response.getBody().getData().getGoalName());
        
        verify(retirementGoalService, times(1)).createRetirement(any(), eq(customerId));
    }

    @Test
    @DisplayName("Should create other goal successfully")
    void testCreateOtherGoal() {
        CreateOtherGoalRequest request = new CreateOtherGoalRequest();
        request.setGoalType("EDUCATION");
        request.setGoalName("Education Fund");
        request.setTargetYear(2030);
        request.setTargetAmount(new BigDecimal("500000000"));

        GoalOtherCreateResponse responseData = GoalOtherCreateResponse.builder()
                .goalId(goalId)
                .goalType("EDUCATION")
                .goalName("Education Fund")
                .targetYear(2030)
                .targetAmountPresent(new BigDecimal("500000000"))
                .build();

        when(otherGoalService.createOther(any(), eq(customerId)))
                .thenReturn(responseData);

        ResponseEntity<ResponseWrapper<GoalOtherCreateResponse>> response = 
                goalController.createdGoalOther(customerId, request, locale);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(goalId, response.getBody().getData().getGoalId());
        assertEquals("EDUCATION", response.getBody().getData().getGoalType());
        
        verify(otherGoalService, times(1)).createOther(any(), eq(customerId));
    }

    @Test
    @DisplayName("Should simulate other goal successfully")
    void testSimulateOtherGoal() {
        CreateOtherGoalRequest request = new CreateOtherGoalRequest();
        request.setGoalType("HOUSE");
        request.setGoalName("Dream House");
        request.setTargetYear(2035);
        request.setTargetAmount(new BigDecimal("2000000000"));

        GoalOtherCreateResponse responseData = GoalOtherCreateResponse.builder()
                .goalId(null)
                .goalType("HOUSE")
                .goalName("Dream House")
                .targetYear(2035)
                .targetAmountPresent(new BigDecimal("2000000000"))
                .build();

        when(otherGoalService.simulateOther(any(), eq(customerId)))
                .thenReturn(responseData);

        ResponseEntity<ResponseWrapper<GoalOtherCreateResponse>> response = 
                goalController.simulateOther(customerId, request, locale);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData().getGoalId());
        assertEquals("HOUSE", response.getBody().getData().getGoalType());
        
        verify(otherGoalService, times(1)).simulateOther(any(), eq(customerId));
    }

    @Test
    @DisplayName("Should simulate retirement goal successfully")
    void testSimulateRetirementGoal() {
        CreateRetirementGoalRequest request = new CreateRetirementGoalRequest();
        request.setGoalType("RETIREMENT");
        request.setGoalName("Retirement Plan");
        request.setTargetAge(60);
        request.setMonthlyExpense(new BigDecimal("15000000"));
        request.setYearsAfterRetirement(25);

        RetirementCreateResponse responseData = RetirementCreateResponse.builder()
                .goalId(null)
                .goalType("RETIREMENT")
                .goalName("Retirement Plan")
                .targetAge(60)
                .build();

        when(retirementGoalService.simulateRetirement(any(), eq(customerId)))
                .thenReturn(responseData);

        ResponseEntity<ResponseWrapper<RetirementCreateResponse>> response = 
                goalController.simulateRetirement(customerId, request, locale);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData().getGoalId());
        assertEquals("RETIREMENT", response.getBody().getData().getGoalType());
        
        verify(retirementGoalService, times(1)).simulateRetirement(any(), eq(customerId));
    }

    @Test
    @DisplayName("Should list all goals for customer")
    void testListGoals() {
        GoalSummary goal1 = GoalSummary.builder()
                .goalId(UUID.randomUUID())
                .goalType("RETIREMENT")
                .goalName("Retirement")
                .targetAmount(new BigDecimal("1000000000"))
                .targetDate(LocalDate.of(2030, 12, 31))
                .createdAt(OffsetDateTime.now())
                .build();

        GoalSummary goal2 = GoalSummary.builder()
                .goalId(UUID.randomUUID())
                .goalType("EDUCATION")
                .goalName("Education")
                .targetAmount(new BigDecimal("500000000"))
                .targetDate(LocalDate.of(2028, 12, 31))
                .createdAt(OffsetDateTime.now())
                .build();

        List<GoalSummary> goals = Arrays.asList(goal1, goal2);

        when(goalQueryService.list(customerId)).thenReturn(goals);

        ResponseEntity<ResponseWrapper<List<GoalSummary>>> response = 
                goalController.listGoals(customerId, locale);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().getData().size());
        
        verify(goalQueryService, times(1)).list(customerId);
    }

    @Test
    @DisplayName("Should get goal detail by ID")
    void testGetGoalDetail() {
        GoalSummary goal = GoalSummary.builder()
                .goalId(goalId)
                .goalType("RETIREMENT")
                .goalName("My Retirement")
                .targetAmount(new BigDecimal("1000000000"))
                .targetDate(LocalDate.of(2030, 12, 31))
                .createdAt(OffsetDateTime.now())
                .build();

        when(goalQueryService.get(customerId, goalId)).thenReturn(goal);

        ResponseEntity<ResponseWrapper<GoalSummary>> response = 
                goalController.detailGoals(customerId, goalId, locale);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(goalId, response.getBody().getData().getGoalId());
        assertEquals("RETIREMENT", response.getBody().getData().getGoalType());
        
        verify(goalQueryService, times(1)).get(customerId, goalId);
    }

    @Test
    @DisplayName("Should get tracking goals")
    void testTrackingGoals() {
        GoalTrackingItem item1 = GoalTrackingItem.builder()
                .goalId(UUID.randomUUID())
                .goalName("Retirement")
                .targetAmount(new BigDecimal("1000000000"))
                .build();

        List<GoalTrackingItem> items = Arrays.asList(item1);

        when(trackingService.trackingForCustomer(customerId)).thenReturn(items);

        ResponseEntity<ResponseWrapper<List<GoalTrackingItem>>> response = 
                goalController.trackingGoals(customerId, locale);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Retirement", response.getBody().getData().get(0).getGoalName());
        
        verify(trackingService, times(1)).trackingForCustomer(customerId);
    }

    @Test
    @DisplayName("Should edit other goal successfully")
    void testEditOtherGoal() {
        EditOtherGoalRequest request = new EditOtherGoalRequest();
        request.setTargetYear(2032);
        request.setTargetAmount(new BigDecimal("600000000"));

        GoalOtherCreateResponse responseData = GoalOtherCreateResponse.builder()
                .goalId(goalId)
                .goalType("EDUCATION")
                .goalName("Education Fund")
                .targetYear(2032)
                .targetAmountPresent(new BigDecimal("600000000"))
                .build();

        when(otherGoalService.editOther(eq(goalId), eq(customerId), any()))
                .thenReturn(responseData);

        ResponseEntity<ResponseWrapper<GoalOtherCreateResponse>> response = 
                goalController.editGoalsOther(customerId, goalId, request, locale);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(goalId, response.getBody().getData().getGoalId());
        assertEquals(2032, response.getBody().getData().getTargetYear());
        
        verify(otherGoalService, times(1)).editOther(eq(goalId), eq(customerId), any());
    }

    @Test
    @DisplayName("Should edit retirement goal successfully")
    void testEditRetirementGoal() {
        EditRetirementGoalRequest request = new EditRetirementGoalRequest();
        request.setTargetAge(67);
        request.setMonthlyExpense(new BigDecimal("12000000"));
        request.setYearsAfterRetirement(25);

        RetirementCreateResponse responseData = RetirementCreateResponse.builder()
                .goalId(goalId)
                .goalType("RETIREMENT")
                .goalName("My Retirement")
                .targetAge(67)
                .build();

        when(retirementGoalService.editRetirement(eq(goalId), eq(customerId), any()))
                .thenReturn(responseData);

        ResponseEntity<ResponseWrapper<RetirementCreateResponse>> response = 
                goalController.editGoalsRetirement(customerId, goalId, request, locale);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(goalId, response.getBody().getData().getGoalId());
        assertEquals(67, response.getBody().getData().getTargetAge());
        
        verify(retirementGoalService, times(1)).editRetirement(eq(goalId), eq(customerId), any());
    }
}
