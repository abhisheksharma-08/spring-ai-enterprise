
package spring_ai_enterprise.Config;

import tools.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class QdrantHttpConfig {

    @Bean
    public RestClient qdrantRestClient() {

        RestClient.Builder builder = RestClient.builder();

        return builder
                .baseUrl("http://localhost:6333")
                .build();
    }

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
