package com.shopmart.person2;

import com.shopmart.AuthUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Person 2 - Suite 5: Equivalence Class Partitioning (ECP)
 * Groups inputs into valid and invalid equivalence classes for registration and email normalization.
 */
@DisplayName("Person 2: Equivalence Class Partitioning (ECP)")
class EquivalencePartitioningTest {

    @ParameterizedTest(name = "ECP Registration: name=\"{0}\", email=\"{1}\", pass=\"{2}\" -> {3}")
    @CsvSource(nullValues = "NULL", value = {
        // Partition 1: Valid equivalence class
        "Shahriyar, user@shopmart.test, secure123, OK",
        // Partition 2: Missing / blank name
        "'', user@shopmart.test, secure123, All fields are required.",
        "NULL, user@shopmart.test, secure123, All fields are required.",
        // Partition 3: Missing / blank email
        "Shahriyar, '', secure123, All fields are required.",
        "Shahriyar, NULL, secure123, All fields are required.",
        // Partition 4: Missing password
        "Shahriyar, user@shopmart.test, '', All fields are required.",
        "Shahriyar, user@shopmart.test, NULL, All fields are required.",
        // Partition 5: Invalid email format
        "Shahriyar, invalid-email, secure123, Invalid email format.",
        // Partition 6: Password too short
        "Shahriyar, user@shopmart.test, 12345, Password must be at least 6 characters."
    })
    @DisplayName("ECP: Registration input partitions")
    void testRegistrationEquivalencePartitions(String name, String email, String password, String expectedResult) {
        assertEquals(expectedResult, AuthUtils.validateRegistration(name, email, password));
    }

    @ParameterizedTest(name = "ECP Email Normalization: \"{0}\" -> \"{1}\"")
    @CsvSource({
        "'  User@ShopMart.Com  ', user@shopmart.com",
        "DEMO@TEST.ORG, demo@test.org",
        "admin@shopmart.test, admin@shopmart.test"
    })
    @DisplayName("ECP: Email normalization equivalence classes")
    void testEmailNormalizationPartitions(String rawEmail, String expectedNormalized) {
        assertEquals(expectedNormalized, AuthUtils.normalizeEmail(rawEmail));
    }

    @Test
    @DisplayName("ECP: Null email throws IllegalArgumentException")
    void testNullEmailThrows() {
        assertThrows(IllegalArgumentException.class, () -> AuthUtils.normalizeEmail(null));
    }
}
