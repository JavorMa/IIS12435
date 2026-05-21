package hr.algebra.issfinal.model;

import java.math.BigDecimal;
import java.util.Map;

public record Product(
        String id,
        String name,
        String description,
        BigDecimal price,
        String currency,
        String category,
        Integer stock,
        String imageUrl,
        boolean active,
        Map<String, Object> attributes
) {

    public Product {
        attributes = attributes == null ? Map.of() : Map.copyOf(attributes);
    }
}