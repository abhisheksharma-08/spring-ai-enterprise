package spring_ai_enterprise.DTO;

public record TransactionStatusResponse(
        String transactionId,
        String transactionStatus,
        String message
) {}