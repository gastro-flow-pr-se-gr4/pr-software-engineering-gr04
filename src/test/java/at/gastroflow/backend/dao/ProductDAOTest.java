package at.gastroflow.backend.dao;

import at.gastroflow.backend.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class ProductDAOTest {

    private ProductDAO productDAO;
    private Product product;

    @BeforeEach
    public void setUp() throws SQLException {
        productDAO = new ProductDAO();
        productDAO.createTables();

        product = new Product(
                "Wiener Schnitzel",
                new BigDecimal("14.90"),
                "Mit Pommes",
                true,
                "Speisen"
        );
    }

    @AfterEach
    public void cleanUp() throws SQLException {
        if (product != null) {
            productDAO.delete(product.getId());
        }
    }

    @Test
    public void testSaveProduct() throws SQLException {
        productDAO.save(product);

        Product saved = productDAO.findById(product.getId());

        assertNotNull(saved);
        assertEquals(product.getName(), saved.getName());
    }

    @Test
    public void testFindById() throws SQLException {
        productDAO.save(product);

        Product found = productDAO.findById(product.getId());

        assertNotNull(found);
        assertEquals(product.getId(), found.getId());
        assertEquals(product.getPrice(), found.getPrice());
        assertEquals(product.getDescription(), found.getDescription());
        assertEquals(product.getCategory(), found.getCategory());
        assertEquals(product.isAvailable(), found.isAvailable());
    }

    @Test
    public void testDeleteProduct() throws SQLException {
        productDAO.save(product);
        productDAO.delete(product.getId());

        assertNull(productDAO.findById(product.getId()));
    }

    @Test
    public void testUpdateProduct() throws SQLException {
        productDAO.save(product);

        Product updated = new Product(
                product.getId(),
                "Apfelsaft",
                new BigDecimal("4.50"),
                "0,5 Liter",
                true,
                "Getränke"
        );

        productDAO.update(updated);

        Product found = productDAO.findById(product.getId());

        assertNotNull(found);
        assertEquals("Apfelsaft", found.getName());
        assertEquals(new BigDecimal("4.50"), found.getPrice());
        assertEquals("Getränke", found.getCategory());
    }

    @Test
    public void testFindAll() throws SQLException {
        productDAO.save(product);

        List<Product> products = productDAO.findAll();

        assertTrue(products.stream()
                .anyMatch(p -> p.getId().equals(product.getId())));
    }

    @Test
    public void testUnavailableProduct() throws SQLException {
        product = new Product(
                "Pizza",
                new BigDecimal("9.90"),
                "Mit Tomaten",
                false,
                "Speisen"
        );

        productDAO.save(product);
        Product saved = productDAO.findById(product.getId());
        assertNotNull(saved);
        assertFalse(saved.isAvailable());
    }

    @Test
    public void testUpdateAvailability() throws SQLException {
        productDAO.save(product);

        Product updated = new Product(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getDescription(),
                false,
                product.getCategory()
        );

        productDAO.update(updated);
        Product found = productDAO.findById(product.getId());
        assertNotNull(found);
        assertFalse(found.isAvailable());
    }

    @Test
    public void testFindUnknownProduct() throws SQLException {
        UUID id = UUID.randomUUID();
        Product found = productDAO.findById(id);
        assertNull(found);
    }
}
