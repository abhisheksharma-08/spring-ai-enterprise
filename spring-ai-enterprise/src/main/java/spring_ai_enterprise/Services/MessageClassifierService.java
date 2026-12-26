
package spring_ai_enterprise.Services;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.advisor.SessionMemoryAdvisor;
import org.springframework.stereotype.Service;
import spring_ai_enterprise.DTO.MessageRoute;

@Service
public class MessageClassifierService {

    private final ChatClient chatClient;

    public MessageClassifierService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public record RouteDecision(MessageRoute route) {}

    public MessageRoute classify(String message, String sessionId) {

        RouteDecision decision = chatClient.prompt()
                .system("""
                    You are a banking message classifier.

                    Classify the user's message into exactly
                    one of the following routes:

                    NORMAL_CHAT:
                    Greetings, general questions, casual conversation.

                    RAG:
                    Questions about bank policies, rules,
                    procedures and documents.

                    TOOL_CALL:
                    Requests to retrieve account balances,
                    transaction details or account information.

                    REFUND_WORKFLOW:
                    Requests to initiate or process a refund.

                    Return only the structured classification.
                    Do not answer the user's question.
                    Do not execute any action.
                    """)
                .user(message)
                .advisors(a -> a.param(
                        SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY,
                        sessionId
                ))
                .call()
                .entity(RouteDecision.class);

        return decision.route();
    }
}
