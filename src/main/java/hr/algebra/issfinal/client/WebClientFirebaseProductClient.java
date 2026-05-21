package hr.algebra.issfinal.client;

import hr.algebra.issfinal.config.FirebaseProperties;
import hr.algebra.issfinal.exception.FirebaseClientException;
import hr.algebra.issfinal.mapper.ProductMapper;
import hr.algebra.issfinal.model.Product;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;

@Component
public class WebClientFirebaseProductClient implements FirebaseProductClient {

    private static final String PRODUCTS_PATH_PREFIX = "/products/";
    private static final String JSON_SUFFIX = ".json";
    private static final int DEFAULT_TIMEOUT_SECONDS = 10;

    private final WebClient firebaseWebClient;
    private final FirebaseProperties firebaseProperties;
    private final ProductMapper productMapper;
    private final ObjectMapper objectMapper;

    public WebClientFirebaseProductClient(WebClient firebaseWebClient,
                                          FirebaseProperties firebaseProperties,
                                          ProductMapper productMapper,
                                          ObjectMapper objectMapper) {
        this.firebaseWebClient = firebaseWebClient;
        this.firebaseProperties = firebaseProperties;
        this.productMapper = productMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<Product> fetchProducts() {
        try {
            String responseBody = firebaseWebClient.get()
                    .uri(uriBuilder -> {
                        var builder = uriBuilder.path(firebaseProperties.getProductsPath());
                        if (firebaseProperties.getAuthToken() != null && !firebaseProperties.getAuthToken().isBlank()) {
                            builder.queryParam("auth", firebaseProperties.getAuthToken());
                        }
                        return builder.build();
                    })
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, clientResponse -> clientResponse
                            .bodyToMono(String.class)
                            .defaultIfEmpty("Firebase request failed")
                            .map(body -> new FirebaseClientException(
                                "Firebase returned HTTP " + clientResponse.statusCode().value() + ": " + body)))
                    .bodyToMono(String.class)
                    .block(timeout());

            JsonNode response = objectMapper.readTree(responseBody);
            return productMapper.toProducts(response);
        } catch (JsonProcessingException jsonException) {
            throw new FirebaseClientException("Failed to parse Firebase JSON response", jsonException);
        } catch (FirebaseClientException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new FirebaseClientException("Failed to load products from Firebase", exception);
        }
    }

    @Override
    public Product createProduct(Product product) {
        try {
            String productId = java.util.UUID.randomUUID().toString();

            product = new Product(productId, product.name(), product.description(), product.price(), 
                    product.currency(), product.category(), product.stock(), product.imageUrl(), 
                    product.active(), product.attributes());
            
            String productJson = objectMapper.writeValueAsString(product);
            
            firebaseWebClient.put()
                    .uri(uriBuilder -> {
                        var builder = uriBuilder.path(PRODUCTS_PATH_PREFIX + productId + JSON_SUFFIX);
                        if (firebaseProperties.getAuthToken() != null && !firebaseProperties.getAuthToken().isBlank()) {
                            builder.queryParam("auth", firebaseProperties.getAuthToken());
                        }
                        return builder.build();
                    })
                    .bodyValue(productJson)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, clientResponse -> clientResponse
                            .bodyToMono(String.class)
                            .map(body -> new FirebaseClientException("Failed to create product: " + body)))
                    .bodyToMono(String.class)
                    .block(timeout());

            return product;
        } catch (JsonProcessingException e) {
            throw new FirebaseClientException("Failed to serialize product", e);
        } catch (RuntimeException e) {
            throw new FirebaseClientException("Failed to create product in Firebase", e);
        }
    }

    @Override
    public Product updateProduct(String productId, Product product) {
        try {

            product = new Product(productId, product.name(), product.description(), product.price(), 
                    product.currency(), product.category(), product.stock(), product.imageUrl(), 
                    product.active(), product.attributes());
            
            String productJson = objectMapper.writeValueAsString(product);
            
            firebaseWebClient.put()
                    .uri(uriBuilder -> {
                        var builder = uriBuilder.path(PRODUCTS_PATH_PREFIX + productId + JSON_SUFFIX);
                        if (firebaseProperties.getAuthToken() != null && !firebaseProperties.getAuthToken().isBlank()) {
                            builder.queryParam("auth", firebaseProperties.getAuthToken());
                        }
                        return builder.build();
                    })
                    .bodyValue(productJson)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, clientResponse -> clientResponse
                            .bodyToMono(String.class)
                            .map(body -> new FirebaseClientException("Failed to update product: " + body)))
                    .bodyToMono(String.class)
                    .block(timeout());

            return product;
        } catch (JsonProcessingException e) {
            throw new FirebaseClientException("Failed to serialize product", e);
        } catch (RuntimeException e) {
            throw new FirebaseClientException("Failed to update product in Firebase", e);
        }
    }

    @Override
    public void deleteProduct(String productId) {
        try {
            firebaseWebClient.delete()
                    .uri(uriBuilder -> {
                        var builder = uriBuilder.path(PRODUCTS_PATH_PREFIX + productId + JSON_SUFFIX);
                        if (firebaseProperties.getAuthToken() != null && !firebaseProperties.getAuthToken().isBlank()) {
                            builder.queryParam("auth", firebaseProperties.getAuthToken());
                        }
                        return builder.build();
                    })
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, clientResponse -> clientResponse
                            .bodyToMono(String.class)
                            .map(body -> new FirebaseClientException("Failed to delete product: " + body)))
                    .bodyToMono(Void.class)
                    .block(timeout());
        } catch (RuntimeException e) {
            throw new FirebaseClientException("Failed to delete product in Firebase", e);
        }
    }

    private Duration timeout() {
        Duration configuredTimeout = firebaseProperties.getTimeout();
        return configuredTimeout == null ? Duration.ofSeconds(DEFAULT_TIMEOUT_SECONDS) : configuredTimeout;
    }
}
