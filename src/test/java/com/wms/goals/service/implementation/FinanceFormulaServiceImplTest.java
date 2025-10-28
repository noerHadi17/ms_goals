package com.wms.goals.service.implementation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("FinanceFormulaServiceImpl Tests")
class FinanceFormulaServiceImplTest {

    private FinanceFormulaServiceImpl financeService;

    @BeforeEach
    void setUp() {
        financeService = new FinanceFormulaServiceImpl();
    }

    @Test
    @DisplayName("Should calculate power correctly")
    void testPow() {
        BigDecimal base = new BigDecimal("1.05");
        int exponent = 10;

        BigDecimal result = financeService.pow(base, exponent);

        assertNotNull(result);
        assertTrue(result.compareTo(new BigDecimal("1.62")) > 0);
        assertTrue(result.compareTo(new BigDecimal("1.63")) < 0);
    }

    @Test
    @DisplayName("Should handle power of zero")
    void testPowZero() {
        BigDecimal base = new BigDecimal("2.0");
        int exponent = 0;

        BigDecimal result = financeService.pow(base, exponent);

        assertEquals(0, BigDecimal.ONE.compareTo(result.setScale(0, RoundingMode.HALF_UP)));
    }

    @Test
    @DisplayName("Should handle power of one")
    void testPowOne() {
        BigDecimal base = new BigDecimal("5.5");
        int exponent = 1;

        BigDecimal result = financeService.pow(base, exponent);

        assertEquals(0, base.compareTo(result.setScale(1, RoundingMode.HALF_UP)));
    }

    @Test
    @DisplayName("Should calculate compound interest correctly")
    void testCompound() {
        BigDecimal present = new BigDecimal("1000000");
        double monthlyRate = 0.005; // 0.5% per month
        int months = 12;

        BigDecimal future = financeService.compound(present, monthlyRate, months);

        assertNotNull(future);
        assertTrue(future.compareTo(present) > 0);
        // Should be approximately 1061677.81
        assertTrue(future.compareTo(new BigDecimal("1060000")) > 0);
        assertTrue(future.compareTo(new BigDecimal("1070000")) < 0);
    }

    @Test
    @DisplayName("Should return present value when months is zero")
    void testCompoundZeroMonths() {
        BigDecimal present = new BigDecimal("1000000");
        double monthlyRate = 0.005;
        int months = 0;

        BigDecimal future = financeService.compound(present, monthlyRate, months);

        assertEquals(present, future);
    }

    @Test
    @DisplayName("Should return present value when months is negative")
    void testCompoundNegativeMonths() {
        BigDecimal present = new BigDecimal("1000000");
        double monthlyRate = 0.005;
        int months = -5;

        BigDecimal future = financeService.compound(present, monthlyRate, months);

        assertEquals(present, future);
    }

    @Test
    @DisplayName("Should handle zero interest rate in compound")
    void testCompoundZeroRate() {
        BigDecimal present = new BigDecimal("1000000");
        double monthlyRate = 0.0;
        int months = 12;

        BigDecimal future = financeService.compound(present, monthlyRate, months);

        assertEquals(present, future);
    }

    @Test
    @DisplayName("Should calculate PMT correctly with non-zero rate")
    void testPmt() {
        BigDecimal fvGoal = new BigDecimal("1000000");
        BigDecimal fvLump = BigDecimal.ZERO;
        double monthlyRate = 0.005; // 0.5% per month
        int months = 120; // 10 years

        BigDecimal pmt = financeService.pmt(fvGoal, fvLump, monthlyRate, months);

        assertNotNull(pmt);
        assertTrue(pmt.compareTo(BigDecimal.ZERO) > 0);
        // PMT should be less than fvGoal/months due to interest
        assertTrue(pmt.compareTo(fvGoal.divide(new BigDecimal(months), RoundingMode.HALF_UP)) < 0);
    }

    @Test
    @DisplayName("Should calculate PMT with zero rate")
    void testPmtZeroRate() {
        BigDecimal fvGoal = new BigDecimal("1200000");
        BigDecimal fvLump = BigDecimal.ZERO;
        double monthlyRate = 0.0;
        int months = 120;

        BigDecimal pmt = financeService.pmt(fvGoal, fvLump, monthlyRate, months);

        assertNotNull(pmt);
        // With zero rate, PMT = fvGoal / months
        BigDecimal expected = new BigDecimal("10000");
        assertEquals(0, expected.compareTo(pmt));
    }

    @Test
    @DisplayName("Should calculate PMT with lump sum")
    void testPmtWithLumpSum() {
        BigDecimal fvGoal = new BigDecimal("1000000");
        BigDecimal fvLump = new BigDecimal("200000");
        double monthlyRate = 0.005;
        int months = 120;

        BigDecimal pmt = financeService.pmt(fvGoal, fvLump, monthlyRate, months);

        assertNotNull(pmt);
        assertTrue(pmt.compareTo(BigDecimal.ZERO) > 0);
        
        // PMT with lump sum should be less than without
        BigDecimal pmtWithoutLump = financeService.pmt(fvGoal, BigDecimal.ZERO, monthlyRate, months);
        assertTrue(pmt.compareTo(pmtWithoutLump) < 0);
    }

    @Test
    @DisplayName("Should return zero PMT when months is zero")
    void testPmtZeroMonths() {
        BigDecimal fvGoal = new BigDecimal("1000000");
        BigDecimal fvLump = BigDecimal.ZERO;
        double monthlyRate = 0.005;
        int months = 0;

        BigDecimal pmt = financeService.pmt(fvGoal, fvLump, monthlyRate, months);

        assertEquals(BigDecimal.ZERO, pmt);
    }

    @Test
    @DisplayName("Should return zero PMT when months is negative")
    void testPmtNegativeMonths() {
        BigDecimal fvGoal = new BigDecimal("1000000");
        BigDecimal fvLump = BigDecimal.ZERO;
        double monthlyRate = 0.005;
        int months = -10;

        BigDecimal pmt = financeService.pmt(fvGoal, fvLump, monthlyRate, months);

        assertEquals(BigDecimal.ZERO, pmt);
    }

/* <<<<<<<<<<<<<<  ✨ Windsurf Command ⭐ >>>>>>>>>>>>>>>> */
    /**
     * Tests that the PMT calculation can handle large numbers
     * without overflowing. This test case uses a goal value of 10 billion
     * and a time period of 240 months.
     */
/* <<<<<<<<<<  5a819576-522d-4afe-8410-7254983f542e  >>>>>>>>>>> */
    @Test
    @DisplayName("Should handle large numbers")
    void testPmtLargeNumbers() {
        BigDecimal fvGoal = new BigDecimal("10000000000"); // 10 billion
        BigDecimal fvLump = BigDecimal.ZERO;
        double monthlyRate = 0.005;
        int months = 240;

        BigDecimal pmt = financeService.pmt(fvGoal, fvLump, monthlyRate, months);

        assertNotNull(pmt);
        assertTrue(pmt.compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("Should handle small monthly rates")
    void testPmtSmallRate() {
        BigDecimal fvGoal = new BigDecimal("1000000");
        BigDecimal fvLump = BigDecimal.ZERO;
        double monthlyRate = 0.0001; // 0.01% per month
        int months = 120;

        BigDecimal pmt = financeService.pmt(fvGoal, fvLump, monthlyRate, months);

        assertNotNull(pmt);
        assertTrue(pmt.compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("Should calculate compound with high rate")
    void testCompoundHighRate() {
        BigDecimal present = new BigDecimal("100000");
        double monthlyRate = 0.02; // 2% per month (24% annually)
        int months = 60;

        BigDecimal future = financeService.compound(present, monthlyRate, months);

        assertNotNull(future);
        assertTrue(future.compareTo(present) > 0);
        // Should grow significantly with high rate
        assertTrue(future.compareTo(present.multiply(new BigDecimal("2"))) > 0);
    }

    @Test
    @DisplayName("Should maintain precision in calculations")
    void testPrecision() {
        BigDecimal present = new BigDecimal("123456.789");
        double monthlyRate = 0.00416667; // ~5% annually
        int months = 24;

        BigDecimal future = financeService.compound(present, monthlyRate, months);

        assertNotNull(future);
        // Result should have reasonable precision
        assertTrue(future.scale() >= 0);
    }
}
