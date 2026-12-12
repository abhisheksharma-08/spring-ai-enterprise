package spring_ai_enterprise.Services;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import spring_ai_enterprise.Config.SupportClassification;

@Service
public class AIService {

    private final ChatClient chatClient;





        public AIService(ChatClient chatClient) {
            this.chatClient = chatClient;
        }

        public String chat(String sessionId, String message) {

            return chatClient.prompt()
                    .user(message)
                    .advisors(
                            SessionAdvisors.session(sessionId)
                    )
                    .call()
                    .content();
        }




    public Flux<String> generateStream(String message) {

        return chatClient.prompt()
                .user(message)
                .stream()
                .content();
    }

    public Object generateResponse(String message) {

        Object   response = chatClient.prompt()
                    .user(message)
                    .call().content();

       return response;



//                    .chatResponse();                           //for token result

//        Usage usage = response.getMetadata().getUsage();
//
//        if (usage != null) {
//            System.out.println("Input tokens: "
//                    + usage.getPromptTokens());
//
//            System.out.println("Output tokens: "
//                    + usage.getCompletionTokens());
//
//            System.out.println("Total tokens: "
//                    + usage.getTotalTokens());
//        }

//        return response.getResult().getOutput().getText();


    }
}