package com.wms.goals.repository;

import com.wms.goals.entity.NavBalance;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@DisplayName("NavBalanceRepository Tests")
class NavBalanceRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private NavBalanceRepository navBalanceRepository;

    private UUID productId;

    @BeforeEach
    void setUp() {
        productId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Should save and find NAV balance by ID")
    void testSaveAndFindById() {
        NavBalance navBalance = new NavBalance();
        navBalance.setNavId(UUID.randomUUID());
        navBalance.setIdProduct(productId);
        navBalance.setNavPrice(new BigDecimal("1250.75"));
        navBalance.setNavDate(LocalDate.of(2025, 10, 25));
        navBalance.setCreatedAt(OffsetDateTime.now());

        NavBalance saved = navBalanceRepository.save(navBalance);
        entityManager.flush();

        Optional<NavBalance> found = navBalanceRepository.findById(saved.getNavId());

        assertTrue(found.isPresent());
        assertEquals(productId, found.get().getIdProduct());
        assertEquals(new BigDecimal("1250.75"), found.get().getNavPrice());
        assertEquals(LocalDate.of(2025, 10, 25), found.get().getNavDate());
    }

    @Test
    @DisplayName("Should find top NAV by product ID ordered by date desc")
    void testFindTopByIdProductOrderByNavDateDesc() {
        NavBalance nav1 = new NavBalance();
        nav1.setNavId(UUID.randomUUID());
        nav1.setIdProduct(productId);
        nav1.setNavPrice(new BigDecimal("1000.00"));
        nav1.setNavDate(LocalDate.of(2025, 10, 20));
        nav1.setCreatedAt(OffsetDateTime.now());

        NavBalance nav2 = new NavBalance();
        nav2.setNavId(UUID.randomUUID());
        nav2.setIdProduct(productId);
        nav2.setNavPrice(new BigDecimal("1100.00"));
        nav2.setNavDate(LocalDate.of(2025, 10, 25));
        nav2.setCreatedAt(OffsetDateTime.now());

        NavBalance nav3 = new NavBalance();
        nav3.setNavId(UUID.randomUUID());
        nav3.setIdProduct(productId);
        nav3.setNavPrice(new BigDecimal("1050.00"));
        nav3.setNavDate(LocalDate.of(2025, 10, 22));
        nav3.setCreatedAt(OffsetDateTime.now());

        navBalanceRepository.save(nav1);
        navBalanceRepository.save(nav2);
        navBalanceRepository.save(nav3);
        entityManager.flush();

        Optional<NavBalance> latest = navBalanceRepository.findTopByIdProductOrderByNavDateDesc(productId);

        assertTrue(latest.isPresent());
        assertEquals(LocalDate.of(2025, 10, 25), latest.get().getNavDate());
        assertEquals(new BigDecimal("1100.00"), latest.get().getNavPrice());
    }

    @Test
    @DisplayName("Should find top NAV by product ID and date less than or equal")
    void testFindTopByIdProductAndNavDateLessThanEqualOrderByNavDateDesc() {
        NavBalance nav1 = new NavBalance();
        nav1.setNavId(UUID.randomUUID());
        nav1.setIdProduct(productId);
        nav1.setNavPrice(new BigDecimal("1000.00"));
        nav1.setNavDate(LocalDate.of(2025, 10, 20));
        nav1.setCreatedAt(OffsetDateTime.now());

        NavBalance nav2 = new NavBalance();
        nav2.setNavId(UUID.randomUUID());
        nav2.setIdProduct(productId);
        nav2.setNavPrice(new BigDecimal("1100.00"));
        nav2.setNavDate(LocalDate.of(2025, 10, 25));
        nav2.setCreatedAt(OffsetDateTime.now());

        NavBalance nav3 = new NavBalance();
        nav3.setNavId(UUID.randomUUID());
        nav3.setIdProduct(productId);
        nav3.setNavPrice(new BigDecimal("1050.00"));
        nav3.setNavDate(LocalDate.of(2025, 10, 22));
        nav3.setCreatedAt(OffsetDateTime.now());

        navBalanceRepository.save(nav1);
        navBalanceRepository.save(nav2);
        navBalanceRepository.save(nav3);
        entityManager.flush();

        LocalDate targetDate = LocalDate.of(2025, 10, 23);
        Optional<NavBalance> result = navBalanceRepository
                .findTopByIdProductAndNavDateLessThanEqualOrderByNavDateDesc(productId, targetDate);

        assertTrue(result.isPresent());
        assertEquals(LocalDate.of(2025, 10, 22), result.get().getNavDate());
        assertEquals(new BigDecimal("1050.00"), result.get().getNavPrice());
    }

    @Test
    @DisplayName("Should return empty when no NAV found for product")
    void testFindTopByIdProductNotFound() {
        UUID nonExistentProductId = UUID.randomUUID();

        Optional<NavBalance> result = navBalanceRepository.findTopByIdProductOrderByNavDateDesc(nonExistentProductId);

        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("Should return empty when no NAV found before date")
    void testFindTopByIdProductAndDateNotFound() {
        NavBalance nav = new NavBalance();
        nav.setNavId(UUID.randomUUID());
        nav.setIdProduct(productId);
        nav.setNavPrice(new BigDecimal("1000.00"));
        nav.setNavDate(LocalDate.of(2025, 10, 25));
        nav.setCreatedAt(OffsetDateTime.now());

        navBalanceRepository.save(nav);
        entityManager.flush();

        LocalDate earlierDate = LocalDate.of(2025, 10, 20);
        Optional<NavBalance> result = navBalanceRepository
                .findTopByIdProductAndNavDateLessThanEqualOrderByNavDateDesc(productId, earlierDate);

        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("Should update NAV balance")
    void testUpdateNavBalance() {
        NavBalance navBalance = new NavBalance();
        navBalance.setNavId(UUID.randomUUID());
        navBalance.setIdProduct(productId);
        navBalance.setNavPrice(new BigDecimal("1000.00"));
        navBalance.setNavDate(LocalDate.of(2025, 10, 25));
        navBalance.setCreatedAt(OffsetDateTime.now());

        NavBalance saved = navBalanceRepository.save(navBalance);
        entityManager.flush();

        saved.setNavPrice(new BigDecimal("1500.00"));
        navBalanceRepository.save(saved);
        entityManager.flush();

        Optional<NavBalance> updated = navBalanceRepository.findById(saved.getNavId());

        assertTrue(updated.isPresent());
        assertEquals(new BigDecimal("1500.00"), updated.get().getNavPrice());
    }

    @Test
    @DisplayName("Should delete NAV balance")
    void testDeleteNavBalance() {
        NavBalance navBalance = new NavBalance();
        navBalance.setNavId(UUID.randomUUID());
        navBalance.setIdProduct(productId);
        navBalance.setNavPrice(new BigDecimal("1000.00"));
        navBalance.setNavDate(LocalDate.of(2025, 10, 25));
        navBalance.setCreatedAt(OffsetDateTime.now());

        NavBalance saved = navBalanceRepository.save(navBalance);
        entityManager.flush();

        navBalanceRepository.deleteById(saved.getNavId());
        entityManager.flush();

        Optional<NavBalance> deleted = navBalanceRepository.findById(saved.getNavId());

        assertFalse(deleted.isPresent());
    }
}
