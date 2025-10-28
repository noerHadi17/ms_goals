package com.wms.goals.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MProductType Entity Tests")
class MProductTypeTest {

    private MProductType productType;
    private UUID productTypeId;
    private UUID riskProfileId;

    @BeforeEach
    void setUp() {
        productType = new MProductType();
        productTypeId = UUID.randomUUID();
        riskProfileId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Should create MProductType with all fields")
    void testMProductTypeCreation() {
        productType.setProductTypeId(productTypeId);
        productType.setProductTypeName("Equity Fund");
        productType.setIdRiskProfile(riskProfileId);

        assertNotNull(productType);
        assertEquals(productTypeId, productType.getProductTypeId());
        assertEquals("Equity Fund", productType.getProductTypeName());
        assertEquals(riskProfileId, productType.getIdRiskProfile());
    }

    @Test
    @DisplayName("Should handle null values")
    void testMProductTypeWithNullValues() {
        assertNull(productType.getProductTypeId());
        assertNull(productType.getProductTypeName());
        assertNull(productType.getIdRiskProfile());
    }

    @Test
    @DisplayName("Should update product type fields")
    void testUpdateProductTypeFields() {
        productType.setProductTypeName("Fixed Income");
        assertEquals("Fixed Income", productType.getProductTypeName());

        productType.setProductTypeName("Money Market");
        assertEquals("Money Market", productType.getProductTypeName());
    }

    @Test
    @DisplayName("Should test equals and hashCode")
    void testEqualsAndHashCode() {
        MProductType type1 = new MProductType();
        type1.setProductTypeId(productTypeId);
        type1.setProductTypeName("Equity");

        MProductType type2 = new MProductType();
        type2.setProductTypeId(productTypeId);
        type2.setProductTypeName("Equity");

        assertEquals(type1, type2);
        assertEquals(type1.hashCode(), type2.hashCode());
    }

    @Test
    @DisplayName("Should test toString method")
    void testToString() {
        productType.setProductTypeId(productTypeId);
        productType.setProductTypeName("Test Type");

        String toString = productType.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("MProductType"));
    }
}
