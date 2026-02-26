package com.example.bankcards.util;

public class CardMaskingUtil {

    private CardMaskingUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }

        String lastFour = cardNumber.substring(cardNumber.length() - 4);
        return "**** **** **** " + lastFour;
    }
}
