package at.gastroflow.backend.dto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class ProductDTOTest {

    @Test
    public void testAvailableProductDTO() {
        ProductDTO product = new ProductDTO(
                UUID.randomUUID(),
                "Pizza",
                new BigDecimal("5.00"),
                "Pizza Margherita",
                true,
                "Speisen"
        );

        assertTrue(product.isAvailable());
    }

    @Test
    public void testUnavailableProductDTO() {
        ProductDTO product = new ProductDTO(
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
    public void testProductDTO() {
        UUID id = UUID.randomUUID();

        ProductDTO dto = new ProductDTO(
                id,
                "Pizza",
                new BigDecimal("9.90"),
                "Pizza Margherita",
                true,
                "Speisen"
        );

        assertEquals(id, dto.getId());
        assertEquals("Pizza", dto.getName());
        assertEquals(new BigDecimal("9.90"), dto.getPrice());
        assertEquals("Pizza Margherita", dto.getDescription());
        assertEquals(true, dto.isAvailable());
        assertEquals("Speisen", dto.getCategory());
    }

    @Test
    public void testProductDTOWithoutId() {
        ProductDTO dto = new ProductDTO(
                null,
                "Cola",
                new BigDecimal("3.50"),
                "Getränk",
                true,
                "Getränke"
        );

        assertNull(dto.getId());
    }
}
