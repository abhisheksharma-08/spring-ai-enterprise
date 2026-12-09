package spring_ai_enterprise.Config;


import org.springframework.core.io.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class ChatClientConfig {

    @Value("classpath:/prompts/prompt-review.st")
    private Resource codeReviewPrompt;

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        PromptTemplate template =
                new PromptTemplate(codeReviewPrompt);
        String prompt = template.render(
                Map.of(
                        "name", "Shiva"
                )
        );
        return builder.defaultSystem(prompt)
                .build();
    }
}