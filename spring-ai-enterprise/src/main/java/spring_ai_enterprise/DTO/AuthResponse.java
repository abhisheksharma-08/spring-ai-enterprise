package spring_ai_enterprise.DTO;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {}