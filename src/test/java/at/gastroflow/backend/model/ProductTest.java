package at.gastroflow.backend.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class ProductTest {

    @Test
    public void testUnavailableProduct() {
        Product product = new Product(
                UUID.randomUUID(),
                "Pizza",
                new BigDecimal("5.00"),
                "Pizza Margherita",
                false,
                "Speisen"
        );

        assertFalse(product.isAvailable());
    }

    @Test
    public void testProductCategory() {
        Product product = new Product(
                "Tiramisu",
                new BigDecimal("5.90"),
                "Dessert",
                true,
                "Desserts"
        );

        assertEquals("Desserts", product.getCategory());
    }

    @Test
    public void testProductId() {
        Product product = new Product(
                "Cola",
                new BigDecimal("3.50"),
                "Getränk",
                true,
                "Getränke"
        );

        assertNotNull(product.getId());
    }

    @Test
    public void testProductName() {
        Product product = new Product(
                "Pizza",
                new BigDecimal("9.90"),
                "Pizza Margherita",
                true,
                "Speisen"
        );

        assertEquals("Pizza", product.getName());
    }
}
