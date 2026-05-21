package hr.algebra.issfinal.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "firebase")
public class FirebaseProperties {

    private static final String DEFAULT_PRODUCTS_PATH = "/products.json";

    private String databaseUrl;
    private String authToken;
    private String productsPath;
    private Duration timeout = Duration.ofSeconds(10);

    public String getDatabaseUrl() {
        return databaseUrl;
    }

    public void setDatabaseUrl(String databaseUrl) {
        this.databaseUrl = databaseUrl;
    }

    public String getAuthToken() {
        return authToken;
    }

    public void setAuthToken(String authToken) {
        this.authToken = authToken;
    }

    public String getProductsPath() {
        return productsPath == null || productsPath.isBlank() ? DEFAULT_PRODUCTS_PATH : productsPath;
    }

    public void setProductsPath(String productsPath) {
        this.productsPath = productsPath;
    }

    public Duration getTimeout() {
        return timeout;
    }

    public void setTimeout(Duration timeout) {
        this.timeout = timeout;
    }
}