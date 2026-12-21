package spring_ai_enterprise.Controller;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import spring_ai_enterprise.Workflow.RefundWorkflow;
import spring_ai_enterprise.Workflow.RefundWorkflowService;
import org.springframework.boot.data.autoconfigure.web.DataWebProperties;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import spring_ai_enterprise.DTO.UnifiedChatRequest;
import spring_ai_enterprise.DTO.UnifiedChatResponse;
import spring_ai_enterprise.Services.UnifiedChatService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import spring_ai_enterprise.DTO.ConversationMessageResponse;
import spring_ai_enterprise.DTO.CreateConversationRequest;
import spring_ai_enterprise.DTO.ConversationResponse;
import spring_ai_enterprise.Entity.Conversation;
import spring_ai_enterprise.Services.ConversationHistoryService;
import spring_ai_enterprise.Services.ConversationService;

import java.util.List;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationService conversationService;
    private final ConversationHistoryService conversationHistoryService;
    private final RefundWorkflowService refundWorkflowService;
    private final UnifiedChatService unifiedChatService;

    public ConversationController(
            ConversationService conversationService, ConversationHistoryService conversationHistoryService, RefundWorkflowService refundWorkflowService, UnifiedChatService unifiedChatService) {
        this.conversationService = conversationService;
        this.conversationHistoryService = conversationHistoryService;
        this.refundWorkflowService = refundWorkflowService;
        this.unifiedChatService = unifiedChatService;
    }

    // Create a new conversation
    @PostMapping
    public ResponseEntity<ConversationResponse> createConversation(
            @Valid @RequestBody CreateConversationRequest request) {

        Conversation conversation =
                conversationService.createConversation(request.title());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(conversation));
    }

    // Get all conversations belonging to authenticated user
    @GetMapping
    public ResponseEntity<Page<ConversationResponse>> getMyConversations(
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "updatedAt",
                    direction = Sort.Direction.DESC
            )  Pageable pageable)  {

        Page<ConversationResponse> response =
                conversationService.getMyConversations(pageable)
                        .map(this::toResponse);

        return ResponseEntity.ok(response);
    }

    // Get a particular conversation
    @GetMapping("/{conversationId}")
    public ResponseEntity<ConversationResponse> getConversation(
            @PathVariable String conversationId) {

        Conversation conversation =
                conversationService.getMyConversation(conversationId);

        return ResponseEntity.ok(toResponse(conversation));
    }

    @GetMapping("/{conversationId}/messages")
    public ResponseEntity<List<ConversationMessageResponse>> getConversationMessages(
            @PathVariable String conversationId) {

        List<ConversationMessageResponse> messages =
                conversationHistoryService.getConversationHistory(conversationId);

        return ResponseEntity.ok(messages);
    }

    private ConversationResponse toResponse(Conversation conversation) {

        return new ConversationResponse(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt()
        );
    }
    @GetMapping("/search")
    public ResponseEntity<Page<ConversationResponse>> searchConversations(
            @RequestParam String keyword,
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "updatedAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        Page<ConversationResponse> response =
                conversationService.searchMyConversations(keyword, pageable)
                        .map(this::toResponse);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{conversationId}/refund-workflows")
    public ResponseEntity<RefundWorkflow> startRefundWorkflow(
            @PathVariable String conversationId,
            @RequestParam String accountId) {

        // Verify conversation ownership
        conversationService.getMyConversation(conversationId);

        // Get authenticated user from JWT
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String userId = authentication.getName();

        // Start workflow
        RefundWorkflow workflow =
                refundWorkflowService.createAndStartRefundProcess(
                        userId,
                        conversationId,
                        accountId
                );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(workflow);
    }

    @PostMapping("/{conversationId}/refund-workflows/{workflowId}/approval")
    public ResponseEntity<RefundWorkflow> decideRefundApproval(
            @PathVariable String conversationId,
            @PathVariable String workflowId,
            @RequestParam boolean approved) {

        RefundWorkflow workflow =
                refundWorkflowService.getWorkflow(workflowId);

        if (!workflow.getConversationId().equals(conversationId)) {
            throw new IllegalArgumentException(
                    "Workflow does not belong to this conversation"
            );
        }

        // Validates APPROVER role and updates approval state
        refundWorkflowService.decideApproval(workflowId, approved);

        // Automatically process only if approved
        if (approved) {
            refundWorkflowService.processApprovedRefund(workflowId);
        }

        return ResponseEntity.ok(workflow);
    }

    @PostMapping("/{conversationId}/chat")
    public ResponseEntity<UnifiedChatResponse> chat(
            @PathVariable String conversationId,
            @Valid @RequestBody UnifiedChatRequest request) {

        UnifiedChatResponse response =
                unifiedChatService.chat(
                        conversationId,
                        request.message()
                );

        return ResponseEntity.ok(response);
    }

}