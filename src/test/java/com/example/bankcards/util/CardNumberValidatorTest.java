package com.example.bankcards.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CardNumberValidatorTest {

    @Test
    void testValidCardNumber() {
        assertTrue(CardNumberValidator.isValid("4532015112830366"));
    }

    @Test
    void testInvalidCardNumber() {
        assertFalse(CardNumberValidator.isValid("4532015112830367"));
    }

    @Test
    void testNullCardNumber() {
        assertFalse(CardNumberValidator.isValid(null));
    }

    @Test
    void testShortCardNumber() {
        assertFalse(CardNumberValidator.isValid("123456"));
    }

    @Test
    void testNonNumericCardNumber() {
        assertFalse(CardNumberValidator.isValid("abcd1234567890ef"));
    }
}
