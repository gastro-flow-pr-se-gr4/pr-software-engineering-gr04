package at.gastroflow.backend.mapper;

import at.gastroflow.backend.dto.ProductDTO;
import at.gastroflow.backend.model.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class ProductMapperTest {

    private ProductMapper mapper = new ProductMapper();

    @Test
    public void testToDTO() {
        Product product = new Product(
                "Pizza",
                new BigDecimal("9.90"),
                "Pizza Margherita",
                true,
                "Speisen"
        );

        ProductDTO dto = mapper.toDTO(product);

        assertEquals(product.getId(), dto.getId());
        assertEquals(product.getName(), dto.getName());
        assertEquals(product.getPrice(), dto.getPrice());
        assertEquals(product.getDescription(), dto.getDescription());
        assertEquals(product.isAvailable(), dto.isAvailable());
        assertEquals(product.getCategory(), dto.getCategory());
    }

    @Test
    public void testToEntityWithId() {
        UUID id = UUID.randomUUID();

        ProductDTO dto = new ProductDTO(
                id,
                "Cola",
                new BigDecimal("3.50"),
                "Getränk",
                true,
                "Getränke"
        );

        Product product = mapper.toEntity(dto);

        assertEquals(id, product.getId());
        assertEquals(dto.getName(), product.getName());
        assertEquals(dto.getPrice(), product.getPrice());
        assertEquals(dto.getDescription(), product.getDescription());
        assertEquals(dto.isAvailable(), product.isAvailable());
        assertEquals(dto.getCategory(), product.getCategory());
    }

    @Test
    public void testToEntityWithoutId() {
        ProductDTO dto = new ProductDTO(
                null,
                "Tiramisu",
                new BigDecimal("5.90"),
                "Dessert",
                true,
                "Desserts"
        );

        Product product = mapper.toEntity(dto);

        assertNotNull(product.getId());
        assertNotNull(product.getId());
        assertEquals(dto.getName(), product.getName());
        assertEquals(dto.getPrice(), product.getPrice());
        assertEquals(dto.getDescription(), product.getDescription());
        assertEquals(dto.isAvailable(), product.isAvailable());
        assertEquals(dto.getCategory(), product.getCategory());
    }

    @Test
    public void testUnavailableProduct() {
        Product product = new Product(
                "Pizza",
                new BigDecimal("9.90"),
                "Pizza Margherita",
                false,
                "Speisen"
        );

        ProductDTO dto = mapper.toDTO(product);
        assertFalse(dto.isAvailable());
        Product convertedProduct = mapper.toEntity(dto);
        assertFalse(convertedProduct.isAvailable());
    }
}
