package com.wms.goals.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MProduct Entity Tests")
class MProductTest {

    private MProduct product;
    private UUID productId;
    private UUID productTypeId;

    @BeforeEach
    void setUp() {
        product = new MProduct();
        productId = UUID.randomUUID();
        productTypeId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Should create MProduct with all fields")
    void testMProductCreation() {
        LocalTime cutOffTime = LocalTime.of(14, 30);
        OffsetDateTime updatedAt = OffsetDateTime.now();

        product.setProductId(productId);
        product.setProductName("Mutual Fund A");
        product.setProductType("EQUITY");
        product.setNavPrice(new BigDecimal("1500.50"));
        product.setCutOffTime(cutOffTime);
        product.setProductTypeId(productTypeId);
        product.setUpdatedAt(updatedAt);

        assertNotNull(product);
        assertEquals(productId, product.getProductId());
        assertEquals("Mutual Fund A", product.getProductName());
        assertEquals("EQUITY", product.getProductType());
        assertEquals(new BigDecimal("1500.50"), product.getNavPrice());
        assertEquals(cutOffTime, product.getCutOffTime());
        assertEquals(productTypeId, product.getProductTypeId());
        assertEquals(updatedAt, product.getUpdatedAt());
    }

    @Test
    @DisplayName("Should handle null values")
    void testMProductWithNullValues() {
        assertNull(product.getProductId());
        assertNull(product.getProductName());
        assertNull(product.getProductType());
        assertNull(product.getNavPrice());
        assertNull(product.getCutOffTime());
        assertNull(product.getProductTypeId());
        assertNull(product.getUpdatedAt());
    }

    @Test
    @DisplayName("Should update product fields")
    void testUpdateProductFields() {
        product.setProductName("Fund A");
        product.setNavPrice(new BigDecimal("1000.00"));

        product.setProductName("Fund B");
        product.setNavPrice(new BigDecimal("2000.00"));

        assertEquals("Fund B", product.getProductName());
        assertEquals(new BigDecimal("2000.00"), product.getNavPrice());
    }

    @Test
    @DisplayName("Should handle different product types")
    void testDifferentProductTypes() {
        String[] types = {"EQUITY", "FIXED_INCOME", "MONEY_MARKET", "BALANCED"};

        for (String type : types) {
            product.setProductType(type);
            assertEquals(type, product.getProductType());
        }
    }

    @Test
    @DisplayName("Should handle cut-off time correctly")
    void testCutOffTime() {
        LocalTime morning = LocalTime.of(9, 0);
        LocalTime afternoon = LocalTime.of(15, 30);
        LocalTime evening = LocalTime.of(18, 0);

        product.setCutOffTime(morning);
        assertEquals(morning, product.getCutOffTime());

        product.setCutOffTime(afternoon);
        assertEquals(afternoon, product.getCutOffTime());

        product.setCutOffTime(evening);
        assertEquals(evening, product.getCutOffTime());
    }

    @Test
    @DisplayName("Should handle NAV price precision")
    void testNavPricePrecision() {
        BigDecimal precisePrice = new BigDecimal("1234.567890");
        product.setNavPrice(precisePrice);

        assertEquals(precisePrice, product.getNavPrice());
        assertEquals(0, precisePrice.compareTo(product.getNavPrice()));
    }

    @Test
    @DisplayName("Should test equals and hashCode")
    void testEqualsAndHashCode() {
        MProduct product1 = new MProduct();
        product1.setProductId(productId);
        product1.setProductName("Fund A");

        MProduct product2 = new MProduct();
        product2.setProductId(productId);
        product2.setProductName("Fund A");

        assertEquals(product1, product2);
        assertEquals(product1.hashCode(), product2.hashCode());
    }

    @Test
    @DisplayName("Should test toString method")
    void testToString() {
        product.setProductId(productId);
        product.setProductName("Test Fund");

        String toString = product.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("MProduct"));
    }

    @Test
    @DisplayName("Should handle updatedAt timestamp")
    void testUpdatedAtTimestamp() {
        OffsetDateTime now = OffsetDateTime.now();
        product.setUpdatedAt(now);

        assertEquals(now, product.getUpdatedAt());
        assertNotNull(product.getUpdatedAt());
    }
}
