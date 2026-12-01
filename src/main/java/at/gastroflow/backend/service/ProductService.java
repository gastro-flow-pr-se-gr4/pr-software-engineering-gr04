package at.gastroflow.backend.service;

import at.gastroflow.backend.dao.ProductDAO;
import at.gastroflow.backend.model.Product;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class ProductService {
    private final ProductDAO productDAO =  new ProductDAO();

    public List<Product> getAllProducts() throws SQLException{
        return productDAO.findAll();
    }

    public Product getProductById(UUID id) throws SQLException{
        if(id == null){
            throw new SQLException("Product ID darf nicht null sein!");
        }
        return productDAO.findById(id);
    }

    public void saveProduct(Product product) throws SQLException{
        checkProduct(product);
        productDAO.save(product);
    }

    public void updateProduct(Product product) throws SQLException{
        checkProduct(product);
        productDAO.update(product);
    }

    public void deleteProduct(UUID id) throws SQLException{
        if(id == null){
            throw new IllegalArgumentException("Produkt id darf nicht null sein!");
        }
        productDAO.delete(id);
    }

    public void checkProduct(Product product){
        if(product == null){
            throw new IllegalArgumentException("Produkt darf nicht null sein!");
        }

        if(product.getName() == null || product.getName().isEmpty()){
            throw new IllegalArgumentException("Produktname darf nicht leer sein oder fehlt!");
        }

        if(product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) < 0 ){
            throw new IllegalArgumentException("Preis darf nicht kleiner 0 sein, oder fehlt!");
        }

        if (product.getCategory() == null || product.getCategory().isEmpty()) {
            throw new IllegalArgumentException("Kategorie darf nicht leer sein!");
        }

        if (!product.getCategory().equals("Speisen")
                && !product.getCategory().equals("Getränke")
                && !product.getCategory().equals("Desserts")) {
            throw new IllegalArgumentException("Ungültige Kategorie!");
        }
    }
}
