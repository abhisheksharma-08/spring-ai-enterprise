package spring_ai_enterprise.Services;
import spring_ai_enterprise.DTO.MessageRoute;
import org.springframework.stereotype.Service;
import spring_ai_enterprise.DTO.UnifiedChatResponse;

@Service
public class UnifiedChatService {

    private final AIService aiService;
    private final ConversationService conversationService;
    private final MessageClassifierService classifierService;

    public UnifiedChatService(
            AIService aiService,
            ConversationService conversationService, MessageClassifierService classifierService) {

        this.aiService = aiService;
        this.conversationService = conversationService;
        this.classifierService = classifierService;
    }

    public UnifiedChatResponse chat(
            String conversationId,
            String message) {

        // 1. Verify conversation ownership
        conversationService.getMyConversation(conversationId);

        // 2. Identify the route
        MessageRoute route = classifierService.classify(message);

        System.out.println("Detected Route: " + route);

        // 3. Select the appropriate service
        String answer = switch (route) {

            case NORMAL_CHAT ->
                    aiService.chat(conversationId, message);

            case RAG ->
                    "RAG routing is not connected yet.";

            case TOOL_CALL ->
                    "Tool calling is not connected yet.";

            case REFUND_WORKFLOW ->
                    "Refund workflow is not connected yet.";
        };

        // 4. Update conversation activity
        conversationService.updateConversationActivity(conversationId);

        // 5. Return the response
        return new UnifiedChatResponse(
                conversationId,
                answer
        );
    }
}