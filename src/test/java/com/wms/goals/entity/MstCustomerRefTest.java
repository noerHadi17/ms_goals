package com.wms.goals.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MstCustomerRef Entity Tests")
class MstCustomerRefTest {

    private MstCustomerRef customer;
    private UUID customerId;
    private UUID riskProfileId;

    @BeforeEach
    void setUp() {
        customer = new MstCustomerRef();
        customerId = UUID.randomUUID();
        riskProfileId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Should create MstCustomerRef with all fields")
    void testCustomerCreation() {
        LocalDate dob = LocalDate.of(1990, 5, 15);

        customer.setCustomerId(customerId);
        customer.setEmail("test@example.com");
        customer.setIdRiskProfile(riskProfileId);
        customer.setNik("1234567890123456");
        customer.setPob("Jakarta");
        customer.setDob(dob);

        assertNotNull(customer);
        assertEquals(customerId, customer.getCustomerId());
        assertEquals("test@example.com", customer.getEmail());
        assertEquals(riskProfileId, customer.getIdRiskProfile());
        assertEquals("1234567890123456", customer.getNik());
        assertEquals("Jakarta", customer.getPob());
        assertEquals(dob, customer.getDob());
    }

    @Test
    @DisplayName("Should handle null values")
    void testCustomerWithNullValues() {
        assertNull(customer.getCustomerId());
        assertNull(customer.getEmail());
        assertNull(customer.getIdRiskProfile());
        assertNull(customer.getNik());
        assertNull(customer.getPob());
        assertNull(customer.getDob());
    }

    @Test
    @DisplayName("Should update customer fields")
    void testUpdateCustomerFields() {
        customer.setEmail("old@example.com");
        customer.setNik("1111111111111111");

        customer.setEmail("new@example.com");
        customer.setNik("2222222222222222");

        assertEquals("new@example.com", customer.getEmail());
        assertEquals("2222222222222222", customer.getNik());
    }

    @Test
    @DisplayName("Should handle valid NIK format")
    void testValidNikFormat() {
        String validNik = "3201012345678901";
        customer.setNik(validNik);

        assertEquals(validNik, customer.getNik());
        assertEquals(16, customer.getNik().length());
    }

    @Test
    @DisplayName("Should handle date of birth")
    void testDateOfBirth() {
        LocalDate dob1 = LocalDate.of(1985, 1, 1);
        LocalDate dob2 = LocalDate.of(2000, 12, 31);

        customer.setDob(dob1);
        assertEquals(dob1, customer.getDob());

        customer.setDob(dob2);
        assertEquals(dob2, customer.getDob());
    }

    @Test
    @DisplayName("Should handle place of birth")
    void testPlaceOfBirth() {
        String[] cities = {"Jakarta", "Bandung", "Surabaya", "Medan"};

        for (String city : cities) {
            customer.setPob(city);
            assertEquals(city, customer.getPob());
        }
    }

    @Test
    @DisplayName("Should test equals and hashCode")
    void testEqualsAndHashCode() {
        MstCustomerRef customer1 = new MstCustomerRef();
        customer1.setCustomerId(customerId);
        customer1.setEmail("test@example.com");

        MstCustomerRef customer2 = new MstCustomerRef();
        customer2.setCustomerId(customerId);
        customer2.setEmail("test@example.com");

        assertEquals(customer1, customer2);
        assertEquals(customer1.hashCode(), customer2.hashCode());
    }

    @Test
    @DisplayName("Should test toString method")
    void testToString() {
        customer.setCustomerId(customerId);
        customer.setEmail("test@example.com");

        String toString = customer.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("MstCustomerRef"));
    }

    @Test
    @DisplayName("Should validate email format")
    void testEmailFormat() {
        String[] validEmails = {
            "user@example.com",
            "test.user@domain.co.id",
            "admin@company.org"
        };

        for (String email : validEmails) {
            customer.setEmail(email);
            assertEquals(email, customer.getEmail());
            assertTrue(customer.getEmail().contains("@"));
        }
    }
}
