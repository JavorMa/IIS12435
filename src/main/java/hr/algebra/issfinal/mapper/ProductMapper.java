package hr.algebra.issfinal.mapper;

import hr.algebra.issfinal.model.Product;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class ProductMapper {

    private final ObjectMapper objectMapper;

    public ProductMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<Product> toProducts(JsonNode rootNode) {
        if (rootNode == null || rootNode.isNull() || rootNode.isMissingNode()) {
            return List.of();
        }

        if (!rootNode.isObject()) {
            throw new IllegalArgumentException("Firebase products payload must be a JSON object");
        }

        List<Product> products = new ArrayList<>();
        rootNode.properties().forEach(entry -> products.add(toProduct(entry.getKey(), entry.getValue())));
        return products;
    }

    private Product toProduct(String id, JsonNode node) {
        Map<String, Object> attributes = new LinkedHashMap<>();
        node.properties().forEach(entry -> attributes.put(entry.getKey(), objectMapper.convertValue(entry.getValue(), Object.class)));

        String name = textValue(node, "name").orElse(null);
        String description = textValue(node, "description").orElse(null);
        BigDecimal price = decimalValue(node, "price").orElse(null);
        String currency = textValue(node, "currency").orElse(null);
        String category = textValue(node, "category").orElse(null);
        Integer stock = integerValue(node, "stock").orElse(null);
        String imageUrl = textValue(node, "imageUrl").orElse(null);
        boolean active = booleanValue(node, "active", true);

        attributes.remove("name");
        attributes.remove("description");
        attributes.remove("price");
        attributes.remove("currency");
        attributes.remove("category");
        attributes.remove("stock");
        attributes.remove("imageUrl");
        attributes.remove("active");

        return new Product(id, name, description, price, currency, category, stock, imageUrl, active, attributes);
    }

    private Optional<String> textValue(JsonNode node, String fieldName) {
        JsonNode field = node.get(fieldName);
        return field == null || field.isNull()
                ? Optional.empty()
                : Optional.ofNullable(field.asText(null)).map(String::trim).filter(value -> !value.isBlank());
    }

    private Optional<BigDecimal> decimalValue(JsonNode node, String fieldName) {
        JsonNode field = node.get(fieldName);
        if (field == null || field.isNull()) {
            return Optional.empty();
        }

        if (field.isNumber()) {
            return Optional.of(field.decimalValue());
        }

        String value = field.asText(null);
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }

        return Optional.of(new BigDecimal(value.trim()));
    }

    private Optional<Integer> integerValue(JsonNode node, String fieldName) {
        JsonNode field = node.get(fieldName);
        if (field == null || field.isNull()) {
            return Optional.empty();
        }

        if (field.isInt() || field.isLong() || field.isNumber()) {
            return Optional.of(field.intValue());
        }

        String value = field.asText(null);
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }

        return Optional.of(Integer.valueOf(value.trim()));
    }

    private boolean booleanValue(JsonNode node, String fieldName, boolean defaultValue) {
        JsonNode field = node.get(fieldName);
        if (field == null || field.isNull()) {
            return defaultValue;
        }

        if (field.isBoolean()) {
            return field.booleanValue();
        }

        return Boolean.parseBoolean(field.asText(String.valueOf(defaultValue)));
    }
}