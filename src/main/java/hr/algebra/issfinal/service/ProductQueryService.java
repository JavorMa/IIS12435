package hr.algebra.issfinal.service;

import hr.algebra.issfinal.dto.ProductRequest;
import hr.algebra.issfinal.dto.ProductSummary;

import java.util.List;

public interface ProductQueryService {

    List<ProductSummary> getAllProducts();

    ProductSummary getProductById(String productId);

    List<ProductSummary> searchProducts(String query);

    ProductSummary createProduct(ProductRequest request);

    ProductSummary updateProduct(String productId, ProductRequest request);

    void deleteProduct(String productId);
}