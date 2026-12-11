package at.gastroflow.backend.controller;

import at.gastroflow.backend.dto.ProductDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class ProductControllerTest {

    private ProductController productController;

    @BeforeEach
    public void setUp() {
        productController = new ProductController();
    }

    @Test
    public void testCreateNullProduct() {
        assertThrows(IllegalArgumentException.class, () -> {
            productController.createProduct(null);
        });
    }

    @Test
    public void testUpdateNullProduct() {
        UUID id = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class, () -> {
            productController.updateProduct(id, null);
        });
    }

    @Test
    public void testCreateProductWithEmptyName() {
        ProductDTO product = new ProductDTO(
                null,
                "",
                new BigDecimal("5.00"),
                "Testprodukt",
                true,
                "Speisen"
        );

        assertThrows(IllegalArgumentException.class, () -> {
            productController.createProduct(product);
        });
    }

    @Test
    public void testCreateProductWithNegativePrice() {
        ProductDTO product = new ProductDTO(
                null,
                "Pizza",
                new BigDecimal("-5.00"),
                "Testprodukt",
                true,
                "Speisen"
        );

        assertThrows(IllegalArgumentException.class, () -> {
            productController.createProduct(product);
        });
    }

    @Test
    public void testCreateProductWithInvalidCategory() {
        ProductDTO product = new ProductDTO(
                null,
                "Pizza",
                new BigDecimal("5.00"),
                "Testprodukt",
                true,
                "Sonstiges"
        );

        assertThrows(IllegalArgumentException.class, () -> {
            productController.createProduct(product);
        });
    }
}
