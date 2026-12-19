package spring_ai_enterprise.Tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import spring_ai_enterprise.DTO.AccountBalanceResponse;
import spring_ai_enterprise.DTO.ExternalAccountResponse;
import spring_ai_enterprise.Services.Authorization.AccountAuthorizationService;
import spring_ai_enterprise.Services.ToolsService.BankingAccountService;
import spring_ai_enterprise.Services.ToolsService.ToolInputValidator;
import org.springframework.security.core.context.SecurityContextHolder;


@Component
public class AccountTools {

    private final BankingAccountService bankingAccountService;
    private final ToolInputValidator validator;
    private final AccountAuthorizationService authorizationService;

    public AccountTools(BankingAccountService bankingAccountService, ToolInputValidator validator, AccountAuthorizationService authorizationService) {
        this.bankingAccountService = bankingAccountService;
        this.validator = validator;
        this.authorizationService = authorizationService;
    }

    private static final Logger log =
            LoggerFactory.getLogger(AccountTools.class);

    @Tool(description = """
    Check account information through the external banking service.
    Use this tool when the user asks to retrieve live account
    information from the external banking system.
    """)
    public ExternalAccountResponse checkExternalAccountService(
            @ToolParam(description = "Unique account ID")
            String accountId) throws IOException {

        log.info("External account lookup requested");

        // Step 1: Validate input
        validator.validateAccountId(accountId);

        // Step 2: Extract authenticated user from JWT security context
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {

            throw new SecurityException("User is not authenticated");
        }

        String currentUserId = authentication.getName();

        // Step 3: Verify account ownership
        authorizationService.validateAccountOwnership(
                currentUserId,
                accountId
        );

        // Step 4: Call external banking service only after authorization
        log.info("Authorized external account lookup");

        return bankingAccountService.fetchAccountFromBank(accountId);
    }
    @Tool(description = "Check account balance using account ID")
    public AccountBalanceResponse checkBalance(String accountId) {

        validator.validateAccountId(accountId);

        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new SecurityException("User is not authenticated");
        }

// JWT subject contains USER001 or USER002.
        String currentUserId = authentication.getName();

// Verify that this user owns the requested account.
        authorizationService.validateAccountOwnership(currentUserId, accountId);


        // Keep your existing account balance business logic here.
        if ("ACC101".equalsIgnoreCase(accountId)) {

            log.info("Account balance retrieved successfully");

            return new AccountBalanceResponse(
                    "ACC101",
                    new BigDecimal("25000.00"),
                    "INR",
                    "ACTIVE",
                    null,
                    "Account details retrieved successfully"
            );
        }

        if ("ACC102".equalsIgnoreCase(accountId)) {

            return new AccountBalanceResponse(
                    "ACC102",
                    new BigDecimal("15000.00"),
                    "INR",
                    "ACTIVE",
                    null,
                    "Account details retrieved successfully"
            );
        }

        log.warn("Account lookup unsuccessful: account not found");

        return new AccountBalanceResponse(
                accountId,
                null,
                null,
                null,
                "ACCOUNT_NOT_FOUND",
                "Account does not exist"
        );
    }
    }
