package hr.algebra.issfinal.service;

import hr.algebra.issfinal.client.FirebaseProductClient;
import hr.algebra.issfinal.config.ProductSource;
import hr.algebra.issfinal.dto.ProductRequest;
import hr.algebra.issfinal.dto.ProductSummary;
import hr.algebra.issfinal.exception.ProductNotFoundException;
import hr.algebra.issfinal.source.ProductSourceService;
import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Primary;

import java.util.List;

@Service
@Primary
public class PublicProductService implements ProductQueryService {

    private final FirebaseProductClient firebaseProductClient;
    private final DatabaseProductService databaseProductService;
    private final ProductSourceService productSourceService;
    private final ProductSummaryMapper productSummaryMapper;

    public PublicProductService(FirebaseProductClient firebaseProductClient,
                                DatabaseProductService databaseProductService,
                                ProductSourceService productSourceService,
                                ProductSummaryMapper productSummaryMapper) {
        this.firebaseProductClient = firebaseProductClient;
        this.databaseProductService = databaseProductService;
        this.productSourceService = productSourceService;
        this.productSummaryMapper = productSummaryMapper;
    }

    @Override
    public List<ProductSummary> getAllProducts() {
        if (productSourceService.getCurrentSource() == ProductSource.CUSTOM) {
            return databaseProductService.getAllProducts();
        }

        return firebaseProductClient.fetchProducts().stream().map(productSummaryMapper::toSummary).toList();
    }

    @Override
    public ProductSummary getProductById(String productId) {
        return getAllProducts().stream().filter(product -> product.id().equals(productId)).findFirst()
                .orElseThrow(() -> new ProductNotFoundException(productId));
    }

    @Override
    public List<ProductSummary> searchProducts(String query) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase();
        return getAllProducts().stream().filter(product -> contains(product, normalizedQuery)).toList();
    }

    @Override
    public ProductSummary createProduct(ProductRequest request) {
        return databaseProductService.createProduct(request);
    }

    @Override
    public ProductSummary updateProduct(String productId, ProductRequest request) {
        return databaseProductService.updateProduct(productId, request);
    }

    @Override
    public void deleteProduct(String productId) {
        databaseProductService.deleteProduct(productId);
    }

    private boolean contains(ProductSummary product, String query) {
        return safeContains(product.id(), query)
                || safeContains(product.name(), query)
                || safeContains(product.description(), query)
                || safeContains(product.category(), query)
                || product.attributes().values().stream().map(Object::toString).anyMatch(value -> safeContains(value, query));
    }

    private boolean safeContains(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }
}