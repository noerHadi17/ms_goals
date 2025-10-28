package com.wms.goals.repository;

import com.wms.goals.entity.Portfolio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@DisplayName("PortfolioRepository Tests")
class PortfolioRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PortfolioRepository portfolioRepository;

    private UUID portfolioId;
    private UUID customerId;
    private UUID goalId;
    private UUID productId;

    @BeforeEach
    void setUp() {
        portfolioId = UUID.randomUUID();
        customerId = UUID.randomUUID();
        goalId = UUID.randomUUID();
        productId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Should save and find portfolio by ID")
    void testSaveAndFindById() {
        Portfolio portfolio = new Portfolio();
        portfolio.setPortfolioId(portfolioId);
        portfolio.setIdCustomer(customerId);
        portfolio.setIdGoal(goalId);
        portfolio.setIdProduct(productId);
        portfolio.setCurrentUnit(new BigDecimal("100.50"));

        Portfolio saved = portfolioRepository.save(portfolio);
        entityManager.flush();

        Optional<Portfolio> found = portfolioRepository.findById(portfolioId);

        assertTrue(found.isPresent());
        assertEquals(portfolioId, found.get().getPortfolioId());
        assertEquals(customerId, found.get().getIdCustomer());
        assertEquals(goalId, found.get().getIdGoal());
        assertEquals(new BigDecimal("100.50"), found.get().getCurrentUnit());
    }

    @Test
    @DisplayName("Should find first portfolio by goal ID")
    void testFindFirstByIdGoal() {
        Portfolio portfolio = new Portfolio();
        portfolio.setPortfolioId(portfolioId);
        portfolio.setIdCustomer(customerId);
        portfolio.setIdGoal(goalId);
        portfolio.setIdProduct(productId);
        portfolio.setCurrentUnit(new BigDecimal("50.25"));

        portfolioRepository.save(portfolio);
        entityManager.flush();

        Optional<Portfolio> found = portfolioRepository.findFirstByIdGoal(goalId);

        assertTrue(found.isPresent());
        assertEquals(goalId, found.get().getIdGoal());
        assertEquals(new BigDecimal("50.25"), found.get().getCurrentUnit());
    }

    @Test
    @DisplayName("Should return empty when goal ID not found")
    void testFindFirstByIdGoalNotFound() {
        UUID nonExistentGoalId = UUID.randomUUID();

        Optional<Portfolio> found = portfolioRepository.findFirstByIdGoal(nonExistentGoalId);

        assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("Should update portfolio")
    void testUpdatePortfolio() {
        Portfolio portfolio = new Portfolio();
        portfolio.setPortfolioId(portfolioId);
        portfolio.setIdCustomer(customerId);
        portfolio.setIdGoal(goalId);
        portfolio.setIdProduct(productId);
        portfolio.setCurrentUnit(new BigDecimal("100.00"));

        portfolioRepository.save(portfolio);
        entityManager.flush();

        portfolio.setCurrentUnit(new BigDecimal("200.00"));
        portfolioRepository.save(portfolio);
        entityManager.flush();

        Optional<Portfolio> updated = portfolioRepository.findById(portfolioId);

        assertTrue(updated.isPresent());
        assertEquals(new BigDecimal("200.00"), updated.get().getCurrentUnit());
    }

    @Test
    @DisplayName("Should delete portfolio")
    void testDeletePortfolio() {
        Portfolio portfolio = new Portfolio();
        portfolio.setPortfolioId(portfolioId);
        portfolio.setIdCustomer(customerId);
        portfolio.setIdGoal(goalId);
        portfolio.setIdProduct(productId);
        portfolio.setCurrentUnit(new BigDecimal("100.00"));

        portfolioRepository.save(portfolio);
        entityManager.flush();

        portfolioRepository.deleteById(portfolioId);
        entityManager.flush();

        Optional<Portfolio> deleted = portfolioRepository.findById(portfolioId);

        assertFalse(deleted.isPresent());
    }

    @Test
    @DisplayName("Should find all portfolios")
    void testFindAll() {
        Portfolio portfolio1 = new Portfolio();
        portfolio1.setPortfolioId(UUID.randomUUID());
        portfolio1.setIdGoal(UUID.randomUUID());
        portfolio1.setCurrentUnit(new BigDecimal("100.00"));

        Portfolio portfolio2 = new Portfolio();
        portfolio2.setPortfolioId(UUID.randomUUID());
        portfolio2.setIdGoal(UUID.randomUUID());
        portfolio2.setCurrentUnit(new BigDecimal("200.00"));

        portfolioRepository.save(portfolio1);
        portfolioRepository.save(portfolio2);
        entityManager.flush();

        long count = portfolioRepository.count();

        assertTrue(count >= 2);
    }
}
