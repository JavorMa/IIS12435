package hr.algebra.issfinal.service;

import hr.algebra.issfinal.client.FirebaseProductClient;
import hr.algebra.issfinal.model.Product;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Objects;

@Service
public class DefaultProductService implements ProductService {

    private final FirebaseProductClient firebaseProductClient;

    public DefaultProductService(FirebaseProductClient firebaseProductClient) {
        this.firebaseProductClient = firebaseProductClient;
    }

    @Override
    public List<Product> getAllProducts() {
        return firebaseProductClient.fetchProducts().stream()
                .sorted(Comparator.comparing(product -> Optional.ofNullable(product.name()).orElse(""), String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @Override
    public Optional<Product> getProductById(String productId) {
        return getAllProducts().stream()
                .filter(product -> Objects.equals(product.id(), productId))
                .findFirst();
    }

    @Override
    public List<Product> searchProducts(String query) {
        String normalizedQuery = query.toLowerCase(Locale.ROOT).trim();

        return getAllProducts().stream()
                .filter(product -> matches(product, normalizedQuery))
                .toList();
    }

    private boolean matches(Product product, String query) {
        return containsIgnoreCase(product.id(), query)
                || containsIgnoreCase(product.name(), query)
                || containsIgnoreCase(product.description(), query)
                || containsIgnoreCase(product.category(), query)
                || product.attributes().values().stream().map(Object::toString).anyMatch(value -> containsIgnoreCase(value, query));
    }

    private boolean containsIgnoreCase(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }
}