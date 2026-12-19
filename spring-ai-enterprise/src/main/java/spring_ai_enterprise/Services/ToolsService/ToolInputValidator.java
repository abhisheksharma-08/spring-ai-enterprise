package spring_ai_enterprise.Services.ToolsService;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class ToolInputValidator {

    private static final Pattern ACCOUNT_ID_PATTERN =
            Pattern.compile("^ACC\\d{3}$");

    public void validateAccountId(String accountId) {

        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException(
                    "Account ID cannot be empty"
            );
        }

        if (!ACCOUNT_ID_PATTERN.matcher(accountId).matches()) {
            throw new IllegalArgumentException(
                    "Invalid account ID format"
            );
        }
    }
}