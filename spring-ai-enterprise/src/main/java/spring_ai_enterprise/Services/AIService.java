package spring_ai_enterprise.Services;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AIService {

    private final ChatClient chatClient;

    public AIService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String generateResponse(String message) {

        return  chatClient.prompt()
                    .user(message)
                    .call()
                    .content();


    }
}