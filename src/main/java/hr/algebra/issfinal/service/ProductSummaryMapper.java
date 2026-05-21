package hr.algebra.issfinal.service;

import hr.algebra.issfinal.domain.ProductEntity;
import hr.algebra.issfinal.dto.ProductSummary;
import hr.algebra.issfinal.model.Product;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ProductSummaryMapper {

    public ProductSummary toSummary(Product product) {
        return new ProductSummary(
                product.id(),
                product.name(),
                product.description(),
                product.price(),
                product.currency(),
                product.category(),
                product.stock(),
                product.imageUrl(),
                product.active(),
                product.attributes() == null ? Map.of() : product.attributes()
        );
    }

    public ProductSummary toSummary(ProductEntity entity) {
        return new ProductSummary(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getPrice(),
                entity.getCurrency(),
                entity.getCategory(),
                entity.getStock(),
                entity.getImageUrl(),
                entity.isActive(),
                Map.of()
        );
    }
}