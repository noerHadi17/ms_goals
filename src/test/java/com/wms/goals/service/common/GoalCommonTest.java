package com.wms.goals.service.common;

import com.wms.goals.config.GoalAssumptionProperties;
import com.wms.goals.dto.response.ProjectionPoint;
import com.wms.goals.entity.MstCustomerRef;
import com.wms.goals.entity.MstRiskProfileRef;
import com.wms.goals.repository.MstCustomerRefRepository;
import com.wms.goals.repository.MstRiskProfileRefRepository;
import com.wms.goals.service.interfacing.FinanceFormulaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GoalCommon Tests")
class GoalCommonTest {

    @Mock
    private MstCustomerRefRepository customerRepo;

    @Mock
    private MstRiskProfileRefRepository riskRepo;

    @Mock
    private GoalAssumptionProperties assumptions;

    @Mock
    private FinanceFormulaService finance;

    @InjectMocks
    private GoalCommon goalCommon;

    private UUID customerId;
    private UUID riskProfileId;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();
        riskProfileId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Should validate target age successfully")
    void testRequireTargetAgeValid() {
        Integer targetAge = 65;
        
        int result = goalCommon.requireTargetAge(targetAge);
        
        assertEquals(65, result);
    }

    @Test
    @DisplayName("Should throw exception for null target age")
    void testRequireTargetAgeNull() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> goalCommon.requireTargetAge(null)
        );
        
        assertEquals("TARGET_AGE_INVALID", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception for zero target age")
    void testRequireTargetAgeZero() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> goalCommon.requireTargetAge(0)
        );
        
        assertEquals("TARGET_AGE_INVALID", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception for negative target age")
    void testRequireTargetAgeNegative() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> goalCommon.requireTargetAge(-5)
        );
        
        assertEquals("TARGET_AGE_INVALID", exception.getMessage());
    }

    @Test
    @DisplayName("Should require customer with complete KYC")
    void testRequireCustomerWithKycValid() {
        MstCustomerRef customer = new MstCustomerRef();
        customer.setCustomerId(customerId);
        customer.setNik("1234567890123456");
        customer.setPob("Jakarta");
        customer.setDob(LocalDate.of(1990, 1, 1));

        when(customerRepo.findById(customerId)).thenReturn(Optional.of(customer));

        MstCustomerRef result = goalCommon.requireCustomerWithKyc(customerId);

        assertNotNull(result);
        assertEquals(customerId, result.getCustomerId());
        verify(customerRepo, times(1)).findById(customerId);
    }

    @Test
    @DisplayName("Should throw exception when customer not found")
    void testRequireCustomerNotFound() {
        when(customerRepo.findById(customerId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> goalCommon.requireCustomerWithKyc(customerId)
        );

        assertEquals("CUSTOMER_NOT_FOUND", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when NIK is missing")
    void testRequireCustomerKycMissingNik() {
        MstCustomerRef customer = new MstCustomerRef();
        customer.setCustomerId(customerId);
        customer.setNik(null);
        customer.setPob("Jakarta");
        customer.setDob(LocalDate.of(1990, 1, 1));

        when(customerRepo.findById(customerId)).thenReturn(Optional.of(customer));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> goalCommon.requireCustomerWithKyc(customerId)
        );

        assertEquals("KYC_REQUIRED", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when NIK is dash")
    void testRequireCustomerKycNikDash() {
        MstCustomerRef customer = new MstCustomerRef();
        customer.setCustomerId(customerId);
        customer.setNik("-");
        customer.setPob("Jakarta");
        customer.setDob(LocalDate.of(1990, 1, 1));

        when(customerRepo.findById(customerId)).thenReturn(Optional.of(customer));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> goalCommon.requireCustomerWithKyc(customerId)
        );

        assertEquals("KYC_REQUIRED", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when POB is missing")
    void testRequireCustomerKycMissingPob() {
        MstCustomerRef customer = new MstCustomerRef();
        customer.setCustomerId(customerId);
        customer.setNik("1234567890123456");
        customer.setPob(null);
        customer.setDob(LocalDate.of(1990, 1, 1));

        when(customerRepo.findById(customerId)).thenReturn(Optional.of(customer));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> goalCommon.requireCustomerWithKyc(customerId)
        );

        assertEquals("KYC_REQUIRED", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when DOB is missing")
    void testRequireCustomerKycMissingDob() {
        MstCustomerRef customer = new MstCustomerRef();
        customer.setCustomerId(customerId);
        customer.setNik("1234567890123456");
        customer.setPob("Jakarta");
        customer.setDob(null);

        when(customerRepo.findById(customerId)).thenReturn(Optional.of(customer));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> goalCommon.requireCustomerWithKyc(customerId)
        );

        assertEquals("KYC_REQUIRED", exception.getMessage());
    }

    @Test
    @DisplayName("Should require risk profile successfully")
    void testRequireRiskProfileValid() {
        MstCustomerRef customer = new MstCustomerRef();
        customer.setIdRiskProfile(riskProfileId);

        MstRiskProfileRef riskProfile = new MstRiskProfileRef();
        riskProfile.setRiskProfileId(riskProfileId);
        riskProfile.setProfileType("AGGRESSIVE");

        when(riskRepo.findById(riskProfileId)).thenReturn(Optional.of(riskProfile));
        when(assumptions.findReturnAnnual("AGGRESSIVE")).thenReturn(0.12);

        GoalCommon.RiskProfile result = goalCommon.requireRiskProfile(customer);

        assertNotNull(result);
        assertEquals(riskProfileId, result.getRiskProfileId());
        assertEquals("AGGRESSIVE", result.getProfileType());
        assertEquals(0.12, result.getReturnAnnual());
    }

    @Test
    @DisplayName("Should throw exception when risk profile ID is null")
    void testRequireRiskProfileIdNull() {
        MstCustomerRef customer = new MstCustomerRef();
        customer.setIdRiskProfile(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> goalCommon.requireRiskProfile(customer)
        );

        assertEquals("CRP_REQUIRED", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when risk profile not found")
    void testRequireRiskProfileNotFound() {
        MstCustomerRef customer = new MstCustomerRef();
        customer.setIdRiskProfile(riskProfileId);

        when(riskRepo.findById(riskProfileId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> goalCommon.requireRiskProfile(customer)
        );

        assertEquals("RISK_PROFILE_NOT_FOUND", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when return annual not configured")
    void testRequireRiskProfileReturnNotConfigured() {
        MstCustomerRef customer = new MstCustomerRef();
        customer.setIdRiskProfile(riskProfileId);

        MstRiskProfileRef riskProfile = new MstRiskProfileRef();
        riskProfile.setRiskProfileId(riskProfileId);
        riskProfile.setProfileType("UNKNOWN");

        when(riskRepo.findById(riskProfileId)).thenReturn(Optional.of(riskProfile));
        when(assumptions.findReturnAnnual("UNKNOWN")).thenReturn(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> goalCommon.requireRiskProfile(customer)
        );

        assertEquals("PROFILE_ASSUMPTION_NOT_CONFIGURED", exception.getMessage());
    }

    @Test
    @DisplayName("Should compute target plan successfully")
    void testComputeTargetPlan() {
        LocalDate dob = LocalDate.of(1990, 1, 1);
        int targetAge = 65;

        when(assumptions.getInflationAnnual()).thenReturn(0.03);

        GoalCommon.TargetPlan result = goalCommon.computeTargetPlan(dob, targetAge);

        assertNotNull(result);
        assertNotNull(result.getTargetDate());
        assertTrue(result.getMonths() > 0);
        assertEquals(0.03 / 12.0, result.getMonthlyInflation());
    }

    @Test
    @DisplayName("Should throw exception when target age is less than current age")
    void testComputeTargetPlanAgeTooLow() {
        LocalDate dob = LocalDate.of(1990, 1, 1);
        int targetAge = 20; // Less than current age

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> goalCommon.computeTargetPlan(dob, targetAge)
        );

        assertEquals("TARGET_AGE_INVALID", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when target age is greater than 80")
    void testComputeTargetPlanAgeTooHigh() {
        LocalDate dob = LocalDate.of(1990, 1, 1);
        int targetAge = 85;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> goalCommon.computeTargetPlan(dob, targetAge)
        );

        assertEquals("TARGET_AGE_INVALID", exception.getMessage());
    }

    @Test
    @DisplayName("Should build projections successfully")
    void testBuildProjections() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        int months = 60;
        BigDecimal pmt = new BigDecimal("1000000");
        double rMonthly = 0.005;
        BigDecimal targetFV = new BigDecimal("70000000");

        when(finance.pow(any(BigDecimal.class), anyInt()))
                .thenAnswer(invocation -> {
                    BigDecimal base = invocation.getArgument(0);
                    int exp = invocation.getArgument(1);
                    return new BigDecimal(Math.pow(base.doubleValue(), exp));
                });

        List<ProjectionPoint> result = goalCommon.buildProjections(start, months, pmt, rMonthly, targetFV);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertTrue(result.size() > 0);
        
        // First projection should be at month 0
        ProjectionPoint first = result.get(0);
        assertEquals(0, first.getMonth());
        
        // Last projection should be at target month
        ProjectionPoint last = result.get(result.size() - 1);
        assertEquals(months, last.getMonth());
    }

    @Test
    @DisplayName("Should handle zero monthly rate in projections")
    void testBuildProjectionsZeroRate() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        int months = 24;
        BigDecimal pmt = new BigDecimal("1000000");
        double rMonthly = 0.0;
        BigDecimal targetFV = new BigDecimal("24000000");

        List<ProjectionPoint> result = goalCommon.buildProjections(start, months, pmt, rMonthly, targetFV);

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("Should test RiskProfile inner class")
    void testRiskProfileInnerClass() {
        GoalCommon.RiskProfile riskProfile = new GoalCommon.RiskProfile(
                riskProfileId,
                "MODERATE",
                0.08
        );

        assertEquals(riskProfileId, riskProfile.getRiskProfileId());
        assertEquals("MODERATE", riskProfile.getProfileType());
        assertEquals(0.08, riskProfile.getReturnAnnual());
    }

    @Test
    @DisplayName("Should test TargetPlan inner class")
    void testTargetPlanInnerClass() {
        LocalDate targetDate = LocalDate.of(2030, 12, 31);
        int months = 60;
        double monthlyInflation = 0.0025;

        GoalCommon.TargetPlan targetPlan = new GoalCommon.TargetPlan(
                targetDate,
                months,
                monthlyInflation
        );

        assertEquals(targetDate, targetPlan.getTargetDate());
        assertEquals(months, targetPlan.getMonths());
        assertEquals(monthlyInflation, targetPlan.getMonthlyInflation());
        
        double annualReturn = 0.12;
        assertEquals(annualReturn / 12.0, targetPlan.monthlyReturn(annualReturn));
    }
}
