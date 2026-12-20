package spring_ai_enterprise.DTO;

import java.math.BigDecimal;
import java.time.Instant;

public record BankTransactionResponse(
        String transactionId,
        String accountId,
        BigDecimal amount,
        String type,
        String status,
        Instant transactionDate,
        String description
) {}