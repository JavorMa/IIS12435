package hr.algebra.issfinal.security;

import hr.algebra.issfinal.config.AppProperties;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String ACCESS_TOKEN_COOKIE = "access_token";
    private static final String REFRESH_TOKEN_COOKIE = "refresh_token";

    private final AppProperties appProperties;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;

    public AuthController(AppProperties appProperties,
                          UserDetailsService userDetailsService,
                          JwtService jwtService) {
        this.appProperties = appProperties;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        String username = request.username().trim();
        String password = request.password();

        authenticateConfiguredUser(username, password);

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        String role = userDetails.getAuthorities().stream().findFirst().map(Object::toString).orElse("ROLE_READ_ONLY");
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, accessCookie(accessToken).toString(), refreshCookie(refreshToken).toString())
                .body(new AuthResponse(accessToken, refreshToken, userDetails.getUsername(), role));
    }

    private void authenticateConfiguredUser(String username, String password) {
        String readOnlyUsername = appProperties.getSecurity().getReadOnly().getUsername();
        String readOnlyPassword = appProperties.getSecurity().getReadOnly().getPassword();
        String fullAccessUsername = appProperties.getSecurity().getFullAccess().getUsername();
        String fullAccessPassword = appProperties.getSecurity().getFullAccess().getPassword();

        boolean readOnlyMatch = readOnlyUsername.equals(username) && readOnlyPassword.equals(password);
        boolean fullAccessMatch = fullAccessUsername.equals(username) && fullAccessPassword.equals(password);
        if (!readOnlyMatch && !fullAccessMatch) {
            throw new BadCredentialsException("Bad credentials");
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        String username = jwtService.extractUsername(request.refreshToken());
        if (!"refresh".equals(jwtService.extractTokenType(request.refreshToken()))) {
            throw new IllegalArgumentException("Refresh token expected");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        String role = userDetails.getAuthorities().stream().findFirst().map(Object::toString).orElse("ROLE_READ_ONLY");
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, accessCookie(accessToken).toString(), refreshCookie(refreshToken).toString())
                .body(new AuthResponse(accessToken, refreshToken, userDetails.getUsername(), role));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, clearCookie(ACCESS_TOKEN_COOKIE).toString(), clearCookie(REFRESH_TOKEN_COOKIE).toString())
                .build();
    }

    private ResponseCookie accessCookie(String value) {
        return cookieBuilder(ACCESS_TOKEN_COOKIE, value, Duration.ofMinutes(15)).build();
    }

    private ResponseCookie refreshCookie(String value) {
        return cookieBuilder(REFRESH_TOKEN_COOKIE, value, Duration.ofDays(7)).build();
    }

    private ResponseCookie clearCookie(String name) {
        return cookieBuilder(name, "", Duration.ZERO).build();
    }

    private ResponseCookie.ResponseCookieBuilder cookieBuilder(String name, String value, Duration maxAge) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(maxAge);
    }
}