package at.gastroflow.backend.service;

import at.gastroflow.backend.model.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class ProductServiceTest {

    @Test
    public void testNegaticPrice(){
        ProductService productService = new ProductService();

        Product product = new Product(
                "Pizza",
                new BigDecimal("-5.00"),
                        "Pizza Magherita",
                        true,
                "Speisen"
        );

        assertThrows(IllegalArgumentException.class, () -> {
            productService.saveProduct(product);
        });
    }

    @Test
    public void testEmptyName() {
        ProductService productService = new ProductService();

        Product product = new Product(
                "",
                new BigDecimal("5.00"),
                "Pizza Margherita",
                true,
                "Speisen"
        );

        assertThrows(IllegalArgumentException.class, () -> {
            productService.saveProduct(product);
        });
    }

    @Test
    public void testNullPrice() {
        ProductService productService = new ProductService();

        Product product = new Product(
                "Pizza",
                null,
                "Pizza Margherita",
                true,
                "Speisen"
        );

        assertThrows(IllegalArgumentException.class, () -> {
            productService.saveProduct(product);
        });
    }

    @Test
    public void testNullProduct() {
        ProductService productService = new ProductService();

        assertThrows(IllegalArgumentException.class, () -> {
            productService.saveProduct(null);
        });
    }

    @Test
    public void testNullName() {
        ProductService productService = new ProductService();

        Product product = new Product(
                null,
                new BigDecimal("5.00"),
                "Pizza Margherita",
                true,
                "Speisen"
        );

        assertThrows(IllegalArgumentException.class, () -> {
            productService.saveProduct(product);
        });
    }

    @Test
    public void testUpdateNegativePrice() {
        ProductService productService = new ProductService();

        Product product = new Product(
                "Pizza",
                new BigDecimal("-5.00"),
                "Pizza Margherita",
                true,
                "Speisen"
        );

        assertThrows(IllegalArgumentException.class, () -> {
            productService.updateProduct(product);
        });
    }

    @Test
    public void testValidCategory() {
        ProductService productService = new ProductService();

        Product product = new Product(
                "Pizza",
                new BigDecimal("5.00"),
                "Pizza Margherita",
                true,
                "Speisen"
        );

        assertDoesNotThrow(() -> {
            productService.checkProduct(product);
        });
    }

    @Test
    public void testInvalidCategory() {
        ProductService productService = new ProductService();

        Product product = new Product(
                "Pizza",
                new BigDecimal("5.00"),
                "Pizza Margherita",
                true,
                "Unbekannt"
        );

        assertThrows(IllegalArgumentException.class, () -> {
            productService.saveProduct(product);
        });
    }

    @Test
    public void testEmptyCategory() {
        ProductService productService = new ProductService();

        Product product = new Product(
                "Pizza",
                new BigDecimal("5.00"),
                "Pizza Margherita",
                true,
                ""
        );

        assertThrows(IllegalArgumentException.class, () -> {
            productService.saveProduct(product);
        });
    }

    @Test
    public void testNullCategory() {
        ProductService productService = new ProductService();

        Product product = new Product(
                "Pizza",
                new BigDecimal("5.00"),
                "Pizza Margherita",
                true,
                null
        );

        assertThrows(IllegalArgumentException.class, () -> {
            productService.saveProduct(product);
        });
    }
}
