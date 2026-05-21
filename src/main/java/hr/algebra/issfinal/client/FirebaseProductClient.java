package hr.algebra.issfinal.client;

import hr.algebra.issfinal.model.Product;

import java.util.List;

public interface FirebaseProductClient {

    List<Product> fetchProducts();

    Product createProduct(Product product);

    Product updateProduct(String productId, Product product);

    void deleteProduct(String productId);
}