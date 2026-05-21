package hr.algebra.issfinal.service;

import hr.algebra.issfinal.domain.ProductEntity;
import hr.algebra.issfinal.dto.ProductRequest;
import hr.algebra.issfinal.dto.ProductSummary;
import hr.algebra.issfinal.exception.ProductNotFoundException;
import hr.algebra.issfinal.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class DatabaseProductService implements ProductQueryService {

    private final ProductRepository productRepository;
    private final ProductSummaryMapper productSummaryMapper;

    public DatabaseProductService(ProductRepository productRepository, ProductSummaryMapper productSummaryMapper) {
        this.productRepository = productRepository;
        this.productSummaryMapper = productSummaryMapper;
    }

    @Override
    public List<ProductSummary> getAllProducts() {
        return productRepository.findAll().stream().map(productSummaryMapper::toSummary).toList();
    }

    @Override
    public ProductSummary getProductById(String productId) {
        return productRepository.findById(productId).map(productSummaryMapper::toSummary).orElseThrow(() -> new ProductNotFoundException(productId));
    }

    @Override
    public List<ProductSummary> searchProducts(String query) {
        return productRepository
                .findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrCategoryContainingIgnoreCase(query, query, query)
                .stream().map(productSummaryMapper::toSummary).toList();
    }

    @Override
    public ProductSummary createProduct(ProductRequest request) {
        ProductEntity entity = new ProductEntity();
        entity.setId(UUID.randomUUID().toString());
        applyRequest(entity, request);
        return productSummaryMapper.toSummary(productRepository.save(entity));
    }

    @Override
    public ProductSummary updateProduct(String productId, ProductRequest request) {
        ProductEntity entity = productRepository.findById(productId).orElseThrow(() -> new ProductNotFoundException(productId));
        applyRequest(entity, request);
        return productSummaryMapper.toSummary(productRepository.save(entity));
    }

    @Override
    public void deleteProduct(String productId) {
        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException(productId);
        }
        productRepository.deleteById(productId);
    }

    private void applyRequest(ProductEntity entity, ProductRequest request) {
        entity.setName(request.name());
        entity.setDescription(request.description());
        entity.setPrice(request.price());
        entity.setCurrency(request.currency());
        entity.setCategory(request.category());
        entity.setStock(request.stock());
        entity.setImageUrl(request.imageUrl());
        entity.setActive(request.active());
    }

}