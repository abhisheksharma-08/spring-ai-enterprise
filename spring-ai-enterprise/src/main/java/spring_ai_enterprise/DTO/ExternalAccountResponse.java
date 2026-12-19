package spring_ai_enterprise.DTO;

public record ExternalAccountResponse(
        String accountId,
        String status,
        String message,
        boolean retryable
) {}