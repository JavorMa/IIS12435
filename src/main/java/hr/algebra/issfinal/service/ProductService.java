package hr.algebra.issfinal.service;

import hr.algebra.issfinal.model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductService {

    List<Product> getAllProducts();

    Optional<Product> getProductById(String productId);

    List<Product> searchProducts(String query);
}