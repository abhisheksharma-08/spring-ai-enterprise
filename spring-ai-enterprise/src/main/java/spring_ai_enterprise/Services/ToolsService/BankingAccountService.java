package spring_ai_enterprise.Services.ToolsService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import spring_ai_enterprise.DTO.ExternalAccountResponse;

import java.io.IOException;

@Service
public class BankingAccountService {

    private static final Logger log =
            LoggerFactory.getLogger(BankingAccountService.class);

    @Retryable(
            retryFor = IOException.class,
            maxAttempts = 10,
            backoff = @Backoff(delay = 1000)
    )
    public ExternalAccountResponse fetchAccountFromBank(String accountId)
            throws IOException {

        log.info("Calling external banking service for account: {}", accountId);

        if ("ACC101".equalsIgnoreCase(accountId)
                || "ACC102".equalsIgnoreCase(accountId)) {

            return new ExternalAccountResponse(
                    accountId,
                    "ACTIVE",
                    "Account details retrieved successfully",
                    false
            );
        }

        return new ExternalAccountResponse(
                accountId,
                "ACCOUNT_NOT_FOUND",
                "Account does not exist",
                false
        );
    }

    @Recover
    public ExternalAccountResponse recover(
            IOException exception,
            String accountId) {

        log.error(
                "External banking service failed after retry attempts",
                exception
        );

        return new ExternalAccountResponse(
                accountId,
                "SERVICE_UNAVAILABLE",
                "The banking service is temporarily unavailable.",
                true
        );
    }
}