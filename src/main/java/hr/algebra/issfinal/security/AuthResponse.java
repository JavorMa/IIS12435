package hr.algebra.issfinal.security;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String username,
        String role
) {
}