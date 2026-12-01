package at.gastroflow.backend.controller;

import at.gastroflow.backend.dto.ProductDTO;
import at.gastroflow.backend.mapper.ProductMapper;
import at.gastroflow.backend.model.Product;
import at.gastroflow.backend.service.ProductService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

public class ProductController {

    private final ProductService productService = new ProductService();
    private final ProductMapper productMapper = new ProductMapper();

    public List<ProductDTO> getAllProducts() throws SQLException {
        List<Product> products = productService.getAllProducts();
        List<ProductDTO> productDTOs = new ArrayList<>();

        for (Product product : products) {
            ProductDTO dto = productMapper.toDTO(product);
            productDTOs.add(dto);
        }

        return productDTOs;
    }

    public ProductDTO getProduct(UUID id) throws SQLException {
        Product product = productService.getProductById(id);

        if (product == null) {
            throw new NoSuchElementException("Produkt nicht gefunden!");
        }

        return productMapper.toDTO(product);
    }

    public ProductDTO createProduct(ProductDTO dto) throws SQLException {
        if (dto == null) {
            throw new IllegalArgumentException("Produkt fehlt!");
        }

        Product product = new Product(
                dto.getName(),
                dto.getPrice(),
                dto.getDescription(),
                dto.isAvailable(),
                dto.getCategory()
        );

        productService.saveProduct(product);

        return productMapper.toDTO(product);
    }

    public ProductDTO updateProduct(UUID id, ProductDTO dto) throws SQLException {
        if (dto == null) {
            throw new IllegalArgumentException("Produkt fehlt!");
        }

        if (productService.getProductById(id) == null) {
            throw new NoSuchElementException("Produkt nicht gefunden!");
        }

        Product product = new Product(
                id,
                dto.getName(),
                dto.getPrice(),
                dto.getDescription(),
                dto.isAvailable(),
                dto.getCategory()
        );

        productService.updateProduct(product);

        return productMapper.toDTO(product);
    }

    public void deleteProduct(UUID id) throws SQLException {
        if (productService.getProductById(id) == null) {
            throw new NoSuchElementException("Produkt nicht gefunden!");
        }

        productService.deleteProduct(id);
    }
}
