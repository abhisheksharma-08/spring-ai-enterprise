package spring_ai_enterprise.Config;

import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.SessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import spring_ai_enterprise.Repo.MongoSessionRepository;

@Configuration
public class SessionConfig {

    @Bean
    public SessionRepository sessionRepository(
            MongoTemplate mongoTemplate) {

        return new MongoSessionRepository(mongoTemplate);
    }

    @Bean
    public SessionService sessionService(
            SessionRepository sessionRepository) {

        return DefaultSessionService.builder()
                .sessionRepository(sessionRepository)
                .build();
    }
}

