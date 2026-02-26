package com.example.bankcards.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CardMaskingUtilTest {

    @Test
    void testMaskCardNumber() {
        String cardNumber = "4532015112830366";
        String masked = CardMaskingUtil.maskCardNumber(cardNumber);
        assertEquals("**** **** **** 0366", masked);
    }

    @Test
    void testMaskShortCardNumber() {
        String cardNumber = "123";
        String masked = CardMaskingUtil.maskCardNumber(cardNumber);
        assertEquals("****", masked);
    }

    @Test
    void testMaskNullCardNumber() {
        String masked = CardMaskingUtil.maskCardNumber(null);
        assertEquals("****", masked);
    }
}
