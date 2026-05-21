package hr.algebra.issfinal.mapper;

import hr.algebra.issfinal.model.Product;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ProductMapperTest {

    private final ProductMapper productMapper = new ProductMapper(new ObjectMapper());

    @Test
    void shouldMapFirebasePayloadToProducts() throws Exception {
        String json = """
                {
                  "p1": {
                    "name": "Laptop",
                    "description": "Ultrabook",
                    "price": 1299.99,
                    "currency": "EUR",
                    "category": "Computers",
                    "stock": 7,
                    "imageUrl": "https://example.com/laptop.png",
                    "active": true,
                    "brand": "ACME"
                  },
                  "p2": {
                    "name": "Mouse",
                    "price": "29.50",
                    "active": false
                  }
                }
                """;

        JsonNode rootNode = new ObjectMapper().readTree(json);
        List<Product> products = productMapper.toProducts(rootNode);

        assertThat(products).hasSize(2);

        Product laptop = products.get(0);
        assertThat(laptop.id()).isEqualTo("p1");
        assertThat(laptop.name()).isEqualTo("Laptop");
        assertThat(laptop.price()).isEqualByComparingTo(new BigDecimal("1299.99"));
        assertThat(laptop.attributes()).containsEntry("brand", "ACME");

        Product mouse = products.get(1);
        assertThat(mouse.id()).isEqualTo("p2");
        assertThat(mouse.active()).isFalse();
    }
}