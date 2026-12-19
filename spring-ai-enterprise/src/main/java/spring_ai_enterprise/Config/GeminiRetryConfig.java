
package spring_ai_enterprise.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.support.RetryTemplate;

import java.time.Duration;

@Configuration
public class GeminiRetryConfig {

    @Bean
    public RetryTemplate geminiRetryTemplate() {

        return RetryTemplate.builder()
                .maxAttempts(3)
                .exponentialBackoff(
                        Duration.ofSeconds(1),
                        2.0,
                        Duration.ofSeconds(4)
                )
                .build();
    }
}
