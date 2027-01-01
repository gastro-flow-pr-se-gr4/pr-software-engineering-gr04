package at.gastroflow.frontend.model;

import java.math.BigDecimal;

public class Quantity {

    public static BigDecimal parse(String text, String field) {
        BigDecimal amount;

        try {
            amount = new BigDecimal(text.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Bitte bei „" + field + "“ eine Zahl eingeben, z. B. 1,5.");
        }

        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("„" + field + "“ darf nicht negativ sein.");
        }
        return amount;
    }

    public static String format(BigDecimal amount) {
        return amount.stripTrailingZeros().toPlainString().replace(".", ",");
    }
}
