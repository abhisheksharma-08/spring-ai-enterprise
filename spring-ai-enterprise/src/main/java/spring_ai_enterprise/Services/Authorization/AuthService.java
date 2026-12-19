package spring_ai_enterprise.Services.Authorization;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
public class AuthService {

    private static final Logger log =
            LoggerFactory.getLogger(AuthService.class);

    private final JwtEncoder jwtEncoder;
    private final PasswordEncoder passwordEncoder;
    private final Map<String, UserAccount> users;

    public AuthService(
            JwtEncoder jwtEncoder,
            PasswordEncoder passwordEncoder) {

        this.jwtEncoder = jwtEncoder;
        this.passwordEncoder = passwordEncoder;

        this.users = Map.of(
                "USER001",
                new UserAccount(
                        "USER001",
                        passwordEncoder.encode("User001@123"),
                        "CUSTOMER"
                ),
                "USER002",
                new UserAccount(
                        "USER002",
                        passwordEncoder.encode("User002@123"),
                        "CUSTOMER"
                ),"USER003",
                new UserAccount(
                        "USER003",
                        passwordEncoder.encode("User003@123"),
                        "APPROVER"
                )
        );
    }

    public String login(String username, String password) {

        UserAccount user = users.get(username);

        if (user == null ||
                !passwordEncoder.matches(
                        password,
                        user.passwordHash())) {

            log.warn("Failed login attempt for username={}", username);

            throw new IllegalArgumentException(
                    "Invalid username or password"
            );
        }

        Instant now = Instant.now();
        long expiresIn = 1800;

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("spring-ai-enterprise")
                .subject(user.userId())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expiresIn))
                .claim("role", user.role())
                .build();

        JwsHeader header =
                JwsHeader.with(MacAlgorithm.HS256).build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }

    private record UserAccount(
            String userId,
            String passwordHash,
            String role
    ) {}
}