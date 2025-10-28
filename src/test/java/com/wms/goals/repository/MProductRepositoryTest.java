package com.wms.goals.repository;

import com.wms.goals.entity.MProduct;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@DisplayName("MProductRepository Tests")
class MProductRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private MProductRepository productRepository;

    private UUID productTypeId;

    @BeforeEach
    void setUp() {
        productTypeId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Should save and find product by ID")
    void testSaveAndFindById() {
        MProduct product = new MProduct();
        product.setProductId(UUID.randomUUID());
        product.setProductName("Equity Fund A");
        product.setProductType("EQUITY");
        product.setNavPrice(new BigDecimal("1500.50"));
        product.setCutOffTime(LocalTime.of(14, 30));
        product.setProductTypeId(productTypeId);
        product.setUpdatedAt(OffsetDateTime.now());

        MProduct saved = productRepository.save(product);
        entityManager.flush();

        Optional<MProduct> found = productRepository.findById(saved.getProductId());

        assertTrue(found.isPresent());
        assertEquals("Equity Fund A", found.get().getProductName());
        assertEquals("EQUITY", found.get().getProductType());
        assertEquals(new BigDecimal("1500.50"), found.get().getNavPrice());
    }

    @Test
    @DisplayName("Should find all products by product type ID")
    void testFindAllByProductTypeId() {
        MProduct product1 = new MProduct();
        product1.setProductId(UUID.randomUUID());
        product1.setProductName("Fund A");
        product1.setProductTypeId(productTypeId);
        product1.setNavPrice(new BigDecimal("1000.00"));

        MProduct product2 = new MProduct();
        product2.setProductId(UUID.randomUUID());
        product2.setProductName("Fund B");
        product2.setProductTypeId(productTypeId);
        product2.setNavPrice(new BigDecimal("2000.00"));

        productRepository.save(product1);
        productRepository.save(product2);
        entityManager.flush();

        List<MProduct> products = productRepository.findAllByProductTypeId(productTypeId);

        assertNotNull(products);
        assertEquals(2, products.size());
        assertTrue(products.stream().allMatch(p -> p.getProductTypeId().equals(productTypeId)));
    }

    @Test
    @DisplayName("Should find first product by product type ID ordered by name asc")
    void testFindFirstByProductTypeIdOrderByProductNameAsc() {
        MProduct product1 = new MProduct();
        product1.setProductId(UUID.randomUUID());
        product1.setProductName("Zebra Fund");
        product1.setProductTypeId(productTypeId);
        product1.setNavPrice(new BigDecimal("1000.00"));

        MProduct product2 = new MProduct();
        product2.setProductId(UUID.randomUUID());
        product2.setProductName("Alpha Fund");
        product2.setProductTypeId(productTypeId);
        product2.setNavPrice(new BigDecimal("2000.00"));

        MProduct product3 = new MProduct();
        product3.setProductId(UUID.randomUUID());
        product3.setProductName("Beta Fund");
        product3.setProductTypeId(productTypeId);
        product3.setNavPrice(new BigDecimal("1500.00"));

        productRepository.save(product1);
        productRepository.save(product2);
        productRepository.save(product3);
        entityManager.flush();

        Optional<MProduct> first = productRepository.findFirstByProductTypeIdOrderByProductNameAsc(productTypeId);

        assertTrue(first.isPresent());
        assertEquals("Alpha Fund", first.get().getProductName());
    }

    @Test
    @DisplayName("Should return empty when product type ID not found")
    void testFindByProductTypeIdNotFound() {
        UUID nonExistentTypeId = UUID.randomUUID();

        List<MProduct> products = productRepository.findAllByProductTypeId(nonExistentTypeId);

        assertNotNull(products);
        assertTrue(products.isEmpty());
    }

    @Test
    @DisplayName("Should update product")
    void testUpdateProduct() {
        MProduct product = new MProduct();
        product.setProductId(UUID.randomUUID());
        product.setProductName("Old Name");
        product.setNavPrice(new BigDecimal("1000.00"));
        product.setProductTypeId(productTypeId);

        MProduct saved = productRepository.save(product);
        entityManager.flush();

        saved.setProductName("New Name");
        saved.setNavPrice(new BigDecimal("2000.00"));
        saved.setUpdatedAt(OffsetDateTime.now());
        productRepository.save(saved);
        entityManager.flush();

        Optional<MProduct> updated = productRepository.findById(saved.getProductId());

        assertTrue(updated.isPresent());
        assertEquals("New Name", updated.get().getProductName());
        assertEquals(new BigDecimal("2000.00"), updated.get().getNavPrice());
    }

    @Test
    @DisplayName("Should delete product")
    void testDeleteProduct() {
        MProduct product = new MProduct();
        product.setProductId(UUID.randomUUID());
        product.setProductName("Test Fund");
        product.setProductTypeId(productTypeId);

        MProduct saved = productRepository.save(product);
        entityManager.flush();

        productRepository.deleteById(saved.getProductId());
        entityManager.flush();

        Optional<MProduct> deleted = productRepository.findById(saved.getProductId());

        assertFalse(deleted.isPresent());
    }

    @Test
    @DisplayName("Should handle cut-off time")
    void testCutOffTime() {
        LocalTime cutOff = LocalTime.of(15, 30);

        MProduct product = new MProduct();
        product.setProductId(UUID.randomUUID());
        product.setProductName("Fund with CutOff");
        product.setCutOffTime(cutOff);
        product.setProductTypeId(productTypeId);

        MProduct saved = productRepository.save(product);
        entityManager.flush();

        Optional<MProduct> found = productRepository.findById(saved.getProductId());

        assertTrue(found.isPresent());
        assertEquals(cutOff, found.get().getCutOffTime());
    }
}
