package spring_ai_enterprise.Services;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import spring_ai_enterprise.DTO.MessageRoute;
import org.springframework.stereotype.Service;
import spring_ai_enterprise.DTO.UnifiedChatResponse;
import spring_ai_enterprise.DTO.RagDTO.RagRequest;
import spring_ai_enterprise.DTO.RagDTO.RagResponse;
import spring_ai_enterprise.Services.RagService.RagService;
import spring_ai_enterprise.Services.ToolsService.ToolCallingService;
import spring_ai_enterprise.Tools.TransactionTools;
import spring_ai_enterprise.Workflow.RefundWorkflowService;

@Service
public class UnifiedChatService {

    private final AIService aiService;
    private final ConversationService conversationService;
    private final MessageClassifierService messageClassifierService;
    private final RagService ragService;
    private final ToolCallingService toolCallingService;
    private final RefundWorkflowService refundWorkflowService;

    private static final Logger log =
            LoggerFactory.getLogger(TransactionTools.class);


    public UnifiedChatService(
            AIService aiService,
            ConversationService conversationService, MessageClassifierService classifierService, RagService ragService, ToolCallingService toolCallingService, RefundWorkflowService refundWorkflowService) {

        this.aiService = aiService;
        this.conversationService = conversationService;
        this.messageClassifierService = classifierService;
        this.ragService = ragService;
        this.toolCallingService = toolCallingService;
        this.refundWorkflowService = refundWorkflowService;
    }

    private String extractAccountId(String message) {

        java.util.regex.Matcher matcher =
                java.util.regex.Pattern
                        .compile("\\bACC\\d+\\b", java.util.regex.Pattern.CASE_INSENSITIVE)
                        .matcher(message);

        if (matcher.find()) {
            return matcher.group().toUpperCase();
        }

        return null;
    }

    public UnifiedChatResponse chat(
            String conversationId,
            String message) {

        // 1. Verify conversation ownership
        var conversation =
                conversationService.getMyConversation(conversationId);

        log.info("Message: "+ message);



        // 2. Identify the route
        // 2. Check whether this conversation is waiting for an account ID
        var pendingWorkflow =
                refundWorkflowService.findWorkflowWaitingForAccount(
                        conversation.getUserId(),
                        conversationId
                );

        if (pendingWorkflow != null) {

            String accountId = extractAccountId(message);

            if (accountId == null) {
                conversationService.updateConversationActivity(conversationId);

                return new UnifiedChatResponse(
                        conversationId,
                        "Please provide a valid account ID, for example ACC101."
                );
            }

            var workflow = refundWorkflowService.startRefundProcess(
                    pendingWorkflow.getWorkflowId(),
                    accountId
            );
            conversationService.updateConversationActivity(conversationId);

            return new UnifiedChatResponse(
                    conversationId,
                    "Refund verification completed. Workflow ID: "
                            + workflow.getWorkflowId()
                            + ". Current status: "
                            + workflow.getState()
            );
        }

// 3. Identify the route
        MessageRoute route = messageClassifierService.classify(message, conversationId);

        System.out.println("Detected Route: " + route);

        // 3. Select the appropriate service
        String answer = switch (route) {

            case NORMAL_CHAT ->
                    aiService.chat(conversationId, message);

            case RAG -> {
                RagResponse ragResponse = ragService.askQuestion(
                        new RagRequest(message, "bank-a")
                );

                yield ragResponse.answer();
            }

            case TOOL_CALL ->
                    toolCallingService.chat(conversationId, message);

            case REFUND_WORKFLOW -> {
                var workflow = refundWorkflowService.findWorkflowWaitingForAccount(
                        conversation.getUserId(),
                        conversationId
                );

                if (workflow == null) {
                    refundWorkflowService.startWorkflow(
                            conversation.getUserId(),
                            conversationId
                    );

                    yield "Please provide your account ID (for example, ACC101) to start the refund verification.";
                }

                yield "Please provide your account ID (for example, ACC101).";
            }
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