package hr.algebra.issfinal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Map;

public record ProductRequest(
        @NotBlank String name,
        String description,
        @NotNull BigDecimal price,
        String currency,
        String category,
        Integer stock,
        String imageUrl,
        boolean active,
        Map<String, Object> attributes
) {
}