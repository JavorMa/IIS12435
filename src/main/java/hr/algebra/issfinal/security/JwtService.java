package hr.algebra.issfinal.security;

import hr.algebra.issfinal.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class JwtService {

    private final AppProperties appProperties;

    public JwtService(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    public String generateAccessToken(UserDetails userDetails) {
        return buildToken(userDetails, appProperties.getJwt().getAccessTokenMinutes(), "access");
    }

    public String generateRefreshToken(UserDetails userDetails) {
        return buildToken(userDetails, appProperties.getJwt().getRefreshTokenDays() * 24 * 60, "refresh");
    }

    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    public String extractTokenType(String token) {
        Object tokenType = extractClaims(token).get("tokenType");
        return tokenType == null ? null : tokenType.toString();
    }

    public List<String> extractRoles(String token) {
        Object roles = extractClaims(token).get("roles");
        if (roles instanceof List<?> roleList) {
            return roleList.stream().map(Object::toString).toList();
        }
        return List.of();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        return extractUsername(token).equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    private String buildToken(UserDetails userDetails, long minutesToExpire, String tokenType) {
        Instant now = Instant.now();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
            .toList();

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claims(Map.of(
                        "tokenType", tokenType,
                        "roles", roles
                ))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(minutesToExpire, ChronoUnit.MINUTES)))
                .signWith(signingKey())
                .compact();
    }

    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private boolean isTokenExpired(String token) {
        return extractClaims(token).getExpiration().before(new Date());
    }

    private SecretKey signingKey() {
        byte[] keyBytes = appProperties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}