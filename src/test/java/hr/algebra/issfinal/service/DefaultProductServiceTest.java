package hr.algebra.issfinal.service;

import hr.algebra.issfinal.client.FirebaseProductClient;
import hr.algebra.issfinal.model.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultProductServiceTest {

    @Mock
    private FirebaseProductClient firebaseProductClient;

    @InjectMocks
    private DefaultProductService productService;

    @Test
    void shouldReturnProductByIdAndSearchAcrossFields() {
        Product laptop = new Product(
                "p1",
                "Laptop",
                "Gaming laptop",
                new BigDecimal("1299.99"),
                "EUR",
                "Computers",
                5,
                null,
                true,
                java.util.Map.of("brand", "ACME")
        );
        Product mouse = new Product(
                "p2",
                "Mouse",
                "Wireless mouse",
                new BigDecimal("29.99"),
                "EUR",
                "Accessories",
                12,
                null,
                true,
                java.util.Map.of()
        );

        when(firebaseProductClient.fetchProducts()).thenReturn(List.of(mouse, laptop));

        assertThat(productService.getAllProducts()).extracting(Product::name).containsExactly("Laptop", "Mouse");
        assertThat(productService.getProductById("p1")).hasValueSatisfying(product -> assertThat(product.name()).isEqualTo("Laptop"));
        assertThat(productService.searchProducts("acme")).extracting(Product::id).containsExactly("p1");
    }
}