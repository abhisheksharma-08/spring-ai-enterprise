package spring_ai_enterprise.Services.ToolsService;

import org.springframework.stereotype.Service;
import spring_ai_enterprise.DTO.BankTransactionResponse;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class TransactionService {

    public List<BankTransactionResponse> getTransactions(
            String accountId) {

        if ("ACC101".equalsIgnoreCase(accountId)) {

            return List.of(
                    new BankTransactionResponse(
                            "TXN101",
                            "ACC101",
                            new BigDecimal("2500.00"),
                            "DEBIT",
                            "COMPLETED",
                            Instant.parse("2026-12-19T10:00:00Z"),
                            "Online payment"
                    ),
                    new BankTransactionResponse(
                            "TXN102",
                            "ACC101",
                            new BigDecimal("2500.00"),
                            "DEBIT",
                            "COMPLETED",
                            Instant.parse("2026-12-19T10:02:00Z"),
                            "Online payment"
                    ),
                    new BankTransactionResponse(
                            "TXN103",
                            "ACC101",
                            new BigDecimal("500.00"),
                            "DEBIT",
                            "COMPLETED",
                            Instant.parse("2026-12-19T11:00:00Z"),
                            "Shopping payment"
                    )
            );
        }

        return List.of();
    }
}