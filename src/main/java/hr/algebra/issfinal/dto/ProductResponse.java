package hr.algebra.issfinal.dto;

import java.math.BigDecimal;
import java.util.Map;

public record ProductResponse(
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
}