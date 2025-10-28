package com.wms.goals.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Portfolio Entity Tests")
class PortfolioTest {

    private Portfolio portfolio;
    private UUID portfolioId;
    private UUID customerId;
    private UUID goalId;
    private UUID productId;

    @BeforeEach
    void setUp() {
        portfolio = new Portfolio();
        portfolioId = UUID.randomUUID();
        customerId = UUID.randomUUID();
        goalId = UUID.randomUUID();
        productId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Should create Portfolio with all fields")
    void testPortfolioCreation() {
        portfolio.setPortfolioId(portfolioId);
        portfolio.setIdCustomer(customerId);
        portfolio.setIdGoal(goalId);
        portfolio.setIdProduct(productId);
        portfolio.setCurrentUnit(new BigDecimal("100.50"));

        assertNotNull(portfolio);
        assertEquals(portfolioId, portfolio.getPortfolioId());
        assertEquals(customerId, portfolio.getIdCustomer());
        assertEquals(goalId, portfolio.getIdGoal());
        assertEquals(productId, portfolio.getIdProduct());
        assertEquals(new BigDecimal("100.50"), portfolio.getCurrentUnit());
    }

    @Test
    @DisplayName("Should handle null values")
    void testPortfolioWithNullValues() {
        assertNull(portfolio.getPortfolioId());
        assertNull(portfolio.getIdCustomer());
        assertNull(portfolio.getIdGoal());
        assertNull(portfolio.getIdProduct());
        assertNull(portfolio.getCurrentUnit());
    }

    @Test
    @DisplayName("Should update Portfolio fields")
    void testPortfolioUpdate() {
        portfolio.setPortfolioId(portfolioId);
        portfolio.setCurrentUnit(new BigDecimal("100.00"));

        UUID newPortfolioId = UUID.randomUUID();
        portfolio.setPortfolioId(newPortfolioId);
        portfolio.setCurrentUnit(new BigDecimal("200.00"));

        assertEquals(newPortfolioId, portfolio.getPortfolioId());
        assertEquals(new BigDecimal("200.00"), portfolio.getCurrentUnit());
    }

    @Test
    @DisplayName("Should handle BigDecimal precision")
    void testBigDecimalPrecision() {
        BigDecimal unit = new BigDecimal("123.456789");
        portfolio.setCurrentUnit(unit);

        assertEquals(unit, portfolio.getCurrentUnit());
        assertEquals(0, unit.compareTo(portfolio.getCurrentUnit()));
    }

    @Test
    @DisplayName("Should test equals and hashCode with Lombok")
    void testEqualsAndHashCode() {
        Portfolio portfolio1 = new Portfolio();
        portfolio1.setPortfolioId(portfolioId);
        portfolio1.setIdCustomer(customerId);

        Portfolio portfolio2 = new Portfolio();
        portfolio2.setPortfolioId(portfolioId);
        portfolio2.setIdCustomer(customerId);

        assertEquals(portfolio1, portfolio2);
        assertEquals(portfolio1.hashCode(), portfolio2.hashCode());
    }

    @Test
    @DisplayName("Should test toString method")
    void testToString() {
        portfolio.setPortfolioId(portfolioId);
        portfolio.setIdCustomer(customerId);

        String toString = portfolio.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("Portfolio"));
    }
}
