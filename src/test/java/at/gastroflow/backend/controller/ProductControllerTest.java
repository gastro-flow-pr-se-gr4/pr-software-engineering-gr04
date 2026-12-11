package at.gastroflow.backend.controller;

import at.gastroflow.backend.dao.ProductDAO;
import at.gastroflow.backend.dto.ProductDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class ProductControllerTest {

    private ProductController productController;
    private ProductDAO productDAO;
    private UUID productId;

    @BeforeEach
    public void setUp() throws SQLException {
        productController = new ProductController();
        productDAO = new ProductDAO();
        productDAO.createTables();
    }

    @AfterEach
    public void cleanUp() throws SQLException {
        if (productId != null) {
            productDAO.delete(productId);
        }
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

    @Test
    public void testCreateProduct() throws SQLException {
        ProductDTO product = new ProductDTO(
                null,
                "Testpizza",
                new BigDecimal("10.00"),
                "Mit Tomaten",
                true,
                "Speisen"
        );

        ProductDTO saved = productController.createProduct(product);
        productId = saved.getId();
        assertNotNull(productId);

        ProductDTO found = productController.getProduct(productId);
        assertEquals("Testpizza", found.getName());
        assertEquals(new BigDecimal("10.00"), found.getPrice());
        assertEquals("Speisen", found.getCategory());
        assertTrue(found.isAvailable());
    }

    @Test
    public void testUpdateProduct() throws SQLException {
        ProductDTO product = new ProductDTO(
                null,
                "Testpizza",
                new BigDecimal("10.00"),
                "Mit Tomaten",
                true,
                "Speisen"
        );

        ProductDTO saved = productController.createProduct(product);
        productId = saved.getId();
        ProductDTO updated = new ProductDTO(
                productId,
                "Testpizza Spezial",
                new BigDecimal("12.00"),
                "Mit Käse",
                false,
                "Speisen"
        );

        productController.updateProduct(productId, updated);
        ProductDTO found = productController.getProduct(productId);

        assertEquals("Testpizza Spezial", found.getName());
        assertEquals(new BigDecimal("12.00"), found.getPrice());
        assertFalse(found.isAvailable());
    }

    @Test
    public void testDeleteProduct() throws SQLException {
        ProductDTO product = new ProductDTO(
                null,
                "Testpizza",
                new BigDecimal("10.00"),
                "Mit Tomaten",
                true,
                "Speisen"
        );

        ProductDTO saved = productController.createProduct(product);
        productId = saved.getId();
        productController.deleteProduct(productId);

        assertThrows(NoSuchElementException.class, () -> {
            productController.getProduct(productId);
        });
    }

    @Test
    public void testGetUnknownProduct() {
        UUID id = UUID.randomUUID();

        assertThrows(NoSuchElementException.class, () -> {
            productController.getProduct(id);
        });
    }

    @Test
    public void testDeleteUnknownProduct() {
        UUID id = UUID.randomUUID();

        assertThrows(NoSuchElementException.class, () -> {
            productController.deleteProduct(id);
        });
    }

    @Test
    public void testGetAllProducts() throws SQLException {
        ProductDTO product = new ProductDTO(
                null,
                "Testpizza",
                new BigDecimal("10.00"),
                "Mit Tomaten",
                true,
                "Speisen"
        );

        ProductDTO saved = productController.createProduct(product);
        productId = saved.getId();

        List<ProductDTO> products = productController.getAllProducts();
        boolean found = false;
        for (ProductDTO currentProduct : products) {
            if (currentProduct.getId().equals(productId)) {
                found = true;
            }
        }
        assertTrue(found);
    }
}
