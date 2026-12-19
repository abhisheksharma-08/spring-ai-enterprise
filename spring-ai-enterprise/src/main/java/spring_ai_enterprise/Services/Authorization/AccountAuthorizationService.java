package spring_ai_enterprise.Services.Authorization;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AccountAuthorizationService {

    private static final Logger log =
            LoggerFactory.getLogger(AccountAuthorizationService.class);

    private final Map<String, String> accountOwners = Map.of(
            "ACC101", "USER001",
            "ACC102", "USER002",
            "ACC103", "USER001"
    );

    public void validateAccountOwnership(
            String userId,
            String accountId) {

        String ownerId = accountOwners.get(accountId);

        if (ownerId == null || !ownerId.equals(userId)) {
            log.warn("Unauthorized account access attempt for accountId={}",
                    accountId);

            throw new SecurityException(
                    "You are not authorized to access this account"
            );
        }
    }
}