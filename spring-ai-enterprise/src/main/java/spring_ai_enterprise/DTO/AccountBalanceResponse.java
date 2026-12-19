package spring_ai_enterprise.DTO;

import java.math.BigDecimal;

public record AccountBalanceResponse(
        String accountId,
        BigDecimal balance,
        String currency,
        String accountStatus,
        String errorCode,
        String message
) {}