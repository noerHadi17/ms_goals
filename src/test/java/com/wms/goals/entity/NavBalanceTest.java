package com.wms.goals.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("NavBalance Entity Tests")
class NavBalanceTest {

    private NavBalance navBalance;
    private UUID navId;
    private UUID productId;

    @BeforeEach
    void setUp() {
        navBalance = new NavBalance();
        navId = UUID.randomUUID();
        productId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Should create NavBalance with all fields")
    void testNavBalanceCreation() {
        LocalDate navDate = LocalDate.of(2025, 10, 25);
        OffsetDateTime createdAt = OffsetDateTime.now();

        navBalance.setNavId(navId);
        navBalance.setIdProduct(productId);
        navBalance.setNavPrice(new BigDecimal("1250.75"));
        navBalance.setNavDate(navDate);
        navBalance.setCreatedAt(createdAt);

        assertNotNull(navBalance);
        assertEquals(navId, navBalance.getNavId());
        assertEquals(productId, navBalance.getIdProduct());
        assertEquals(new BigDecimal("1250.75"), navBalance.getNavPrice());
        assertEquals(navDate, navBalance.getNavDate());
        assertEquals(createdAt, navBalance.getCreatedAt());
    }

    @Test
    @DisplayName("Should handle null values")
    void testNavBalanceWithNullValues() {
        assertNull(navBalance.getNavId());
        assertNull(navBalance.getIdProduct());
        assertNull(navBalance.getNavPrice());
        assertNull(navBalance.getNavDate());
        assertNull(navBalance.getCreatedAt());
    }

    @Test
    @DisplayName("Should update NAV balance fields")
    void testUpdateNavBalanceFields() {
        navBalance.setNavPrice(new BigDecimal("1000.00"));
        navBalance.setNavDate(LocalDate.of(2025, 1, 1));

        navBalance.setNavPrice(new BigDecimal("1500.00"));
        navBalance.setNavDate(LocalDate.of(2025, 12, 31));

        assertEquals(new BigDecimal("1500.00"), navBalance.getNavPrice());
        assertEquals(LocalDate.of(2025, 12, 31), navBalance.getNavDate());
    }

    @Test
    @DisplayName("Should handle NAV price precision")
    void testNavPricePrecision() {
        BigDecimal precisePrice = new BigDecimal("1234.567890");
        navBalance.setNavPrice(precisePrice);

        assertEquals(precisePrice, navBalance.getNavPrice());
        assertEquals(0, precisePrice.compareTo(navBalance.getNavPrice()));
    }

    @Test
    @DisplayName("Should handle different NAV dates")
    void testDifferentNavDates() {
        LocalDate[] dates = {
            LocalDate.of(2025, 1, 1),
            LocalDate.of(2025, 6, 15),
            LocalDate.of(2025, 12, 31)
        };

        for (LocalDate date : dates) {
            navBalance.setNavDate(date);
            assertEquals(date, navBalance.getNavDate());
        }
    }

    @Test
    @DisplayName("Should handle createdAt timestamp")
    void testCreatedAtTimestamp() {
        OffsetDateTime now = OffsetDateTime.now();
        navBalance.setCreatedAt(now);

        assertEquals(now, navBalance.getCreatedAt());
        assertNotNull(navBalance.getCreatedAt());
    }

    @Test
    @DisplayName("Should test equals and hashCode")
    void testEqualsAndHashCode() {
        NavBalance nav1 = new NavBalance();
        nav1.setNavId(navId);
        nav1.setIdProduct(productId);

        NavBalance nav2 = new NavBalance();
        nav2.setNavId(navId);
        nav2.setIdProduct(productId);

        assertEquals(nav1, nav2);
        assertEquals(nav1.hashCode(), nav2.hashCode());
    }

    @Test
    @DisplayName("Should test toString method")
    void testToString() {
        navBalance.setNavId(navId);
        navBalance.setNavPrice(new BigDecimal("1000.00"));

        String toString = navBalance.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("NavBalance"));
    }

    @Test
    @DisplayName("Should handle historical NAV data")
    void testHistoricalNavData() {
        LocalDate pastDate = LocalDate.now().minusDays(30);
        OffsetDateTime pastCreatedAt = OffsetDateTime.now().minusDays(30);

        navBalance.setNavDate(pastDate);
        navBalance.setCreatedAt(pastCreatedAt);
        navBalance.setNavPrice(new BigDecimal("1100.00"));

        assertEquals(pastDate, navBalance.getNavDate());
        assertEquals(pastCreatedAt, navBalance.getCreatedAt());
        assertTrue(navBalance.getNavDate().isBefore(LocalDate.now()));
    }

    @Test
    @DisplayName("Should handle zero and negative NAV prices")
    void testEdgeCaseNavPrices() {
        navBalance.setNavPrice(BigDecimal.ZERO);
        assertEquals(BigDecimal.ZERO, navBalance.getNavPrice());

        navBalance.setNavPrice(new BigDecimal("-100.00"));
        assertEquals(new BigDecimal("-100.00"), navBalance.getNavPrice());
    }
}
