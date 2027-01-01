package at.gastroflow.frontend.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class QuantityTest {

    @Test
    public void testParse() {
        assertEquals(new BigDecimal("0.25"), Quantity.parse("0,25", "Menge"));
        assertEquals(new BigDecimal("0.25"), Quantity.parse(" 0.25 ", "Menge"));
        assertEquals(new BigDecimal("0"), Quantity.parse("0", "Menge"));
    }

    @Test
    public void testInvalidValues() {
        assertThrows(IllegalArgumentException.class, () -> Quantity.parse("", "Menge"));
        assertThrows(IllegalArgumentException.class, () -> Quantity.parse("abc", "Menge"));
        assertThrows(IllegalArgumentException.class, () -> Quantity.parse("-1", "Menge"));
    }

    @Test
    public void testFormat() {
        assertEquals("0,25", Quantity.format(new BigDecimal("0.250")));
        assertEquals("10", Quantity.format(new BigDecimal("10")));
        assertEquals("0", Quantity.format(new BigDecimal("0.00")));
    }
}
