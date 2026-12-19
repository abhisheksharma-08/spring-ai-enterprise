package spring_ai_enterprise.Controller;

import jakarta.validation.Valid;

import org.springframework.boot.data.autoconfigure.web.DataWebProperties;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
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

    public ConversationController(
            ConversationService conversationService, ConversationHistoryService conversationHistoryService) {
        this.conversationService = conversationService;
        this.conversationHistoryService = conversationHistoryService;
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

}