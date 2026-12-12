package spring_ai_enterprise.Config;



import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import spring_ai_enterprise.Adviser.CustomerContextAdvisor;
import spring_ai_enterprise.Adviser.RequestAuditAdvisor;
import spring_ai_enterprise.Adviser.ResponseQualityAdvisor;



@Configuration
public class ChatClientConfig {

    @Bean
    public ChatClient chatClient(
            ChatModel chatModel,
            SessionService sessionService) {

        return ChatClient.builder(chatModel)
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService)
                                .memory(memory ->
                                        memory.eventFilter(EventFilter.lastN(50))
                                )
                                .build()
                )
                .build();
    }
}






//@Configuration
//public class AIConfig {
//
//    @Bean
//    public CustomerContextAdvisor customerContextAdvisor() {
//        return new CustomerContextAdvisor(0);
//    }
//
//    @Bean
//    public RequestAuditAdvisor requestAuditAdvisor() {
//        return new RequestAuditAdvisor(10);
//    }
//
//    @Bean
//    public ResponseQualityAdvisor responseQualityAdvisor() {
//        return new ResponseQualityAdvisor(20);
//    }
//
//    @Bean
//    public ChatClient chatClient(
//            ChatModel chatModel,
//            CustomerContextAdvisor customerContextAdvisor,
//            RequestAuditAdvisor requestAuditAdvisor,
//            ResponseQualityAdvisor responseQualityAdvisor) {
//
//        return ChatClient.builder(chatModel)
//                .defaultAdvisors(
//                        customerContextAdvisor,
//                        requestAuditAdvisor,
//                        responseQualityAdvisor
//                )
//                .build();
//    }
//}

//@Configuration
//public class ChatClientConfig {
//
//    @Value("classpath:/prompts/prompt-review.st")
//    private Resource codeReviewPrompt;
//
//    @Bean
//    public ChatClient chatClient(ChatClient.Builder builder) {
//        PromptTemplate template =
//                new PromptTemplate(codeReviewPrompt);
//        String prompt = template.render(
//                Map.of(
//                        "name", "Shiva"
//                )
//        );
//        return builder.defaultSystem(prompt)
//                .build();
//    }
//}