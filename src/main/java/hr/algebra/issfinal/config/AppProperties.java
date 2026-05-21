package hr.algebra.issfinal.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private ProductSource productSource = ProductSource.PUBLIC;
    private final Jwt jwt = new Jwt();
    private final Security security = new Security();
    private String soapGeneratedXml;

    public ProductSource getProductSource() {
        return productSource;
    }

    public void setProductSource(ProductSource productSource) {
        this.productSource = productSource;
    }

    public Jwt getJwt() {
        return jwt;
    }

    public Security getSecurity() {
        return security;
    }

    public String getSoapGeneratedXml() {
        return soapGeneratedXml;
    }

    public void setSoapGeneratedXml(String soapGeneratedXml) {
        this.soapGeneratedXml = soapGeneratedXml;
    }

    public static class Jwt {

        private String secret;
        private long accessTokenMinutes = 15;
        private long refreshTokenDays = 7;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public long getAccessTokenMinutes() {
            return accessTokenMinutes;
        }

        public void setAccessTokenMinutes(long accessTokenMinutes) {
            this.accessTokenMinutes = accessTokenMinutes;
        }

        public long getRefreshTokenDays() {
            return refreshTokenDays;
        }

        public void setRefreshTokenDays(long refreshTokenDays) {
            this.refreshTokenDays = refreshTokenDays;
        }
    }

    public static class Security {

        private final UserCredentials readOnly = new UserCredentials();
        private final UserCredentials fullAccess = new UserCredentials();

        public UserCredentials getReadOnly() {
            return readOnly;
        }

        public UserCredentials getFullAccess() {
            return fullAccess;
        }
    }

    public static class UserCredentials {

        private String username;
        private String password;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}