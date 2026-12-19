package spring_ai_enterprise.Services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.session.SessionRepository;
import org.springframework.boot.data.autoconfigure.web.DataWebProperties;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import spring_ai_enterprise.Entity.Conversation;
import spring_ai_enterprise.Repo.ConversationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class ConversationService {

    private static final Logger log =
            LoggerFactory.getLogger(ConversationService.class);

    private final ConversationRepository conversationRepository;
    private final SessionRepository sessionRepository;

    public ConversationService(
            ConversationRepository conversationRepository, SessionRepository sessionRepository) {
        this.conversationRepository = conversationRepository;
        this.sessionRepository = sessionRepository;
    }

    // Get authenticated user ID from JWT
    private String getCurrentUserId() {

        var authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {

            throw new AccessDeniedException("Authentication required");
        }

        return authentication.getName();
    }

    // Create a new conversation
    public Conversation createConversation(String title) {

        String userId = getCurrentUserId();

        Instant now = Instant.now();

        Conversation conversation = new Conversation(
                UUID.randomUUID().toString(),
                userId,
                title,
                now,
                now
        );
        conversation.setExpiresAt(now.plus(30, ChronoUnit.DAYS));

        Conversation saved = conversationRepository.save(conversation);

        log.info("Conversation created for authenticated user");

        return saved;
    }

    // Get all conversations belonging to current user
    public Page<Conversation> getMyConversations(
            Pageable pageable) {

        String userId = getCurrentUserId();

        return conversationRepository.findAllByUserId(
                userId,
                pageable
        );
    }


    // Verify conversation ownership
    public Conversation getMyConversation(String conversationId) {

        String userId = getCurrentUserId();

        return conversationRepository
                .findByIdAndUserId(conversationId, userId)
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Conversation not found or access denied"
                        )
                );
    }

    public void deleteConversation(String conversationId) {

        // Verify that the conversation belongs to the logged-in user.
        Conversation conversation = getMyConversation(conversationId);

        // Delete associated Spring AI session and all its stored events.
        sessionRepository.delete(conversationId);

        // Delete conversation metadata.
        conversationRepository.delete(conversation);

        log.info("Conversation deleted successfully: {}", conversationId);
    }

    public void updateConversationActivity(String conversationId) {

        Conversation conversation = getMyConversation(conversationId);

        Instant now = Instant.now();

        conversation.setUpdatedAt(now);
        conversation.setExpiresAt(now.plus(30, ChronoUnit.DAYS));

        conversationRepository.save(conversation);

        log.info("Conversation activity updated. ID: {}, expiresAt: {}",
                conversationId, conversation.getExpiresAt());
    }

    public void deleteExpiredConversation(String conversationId) {

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Conversation not found"));

        sessionRepository.delete(conversationId);

        conversationRepository.delete(conversation);

        log.info("Expired conversation deleted successfully: {}", conversationId);
    }

    private String generateConversationTitle(String message) {

        if (message == null || message.isBlank()) {
            return "New Chat";
        }

        String title = message.trim();

        if (title.length() > 40) {
            title = title.substring(0, 40).trim();
        }

        return title;
    }

    public void updateTitleFromFirstMessage(
            String conversationId,
            String message) {

        Conversation conversation = getMyConversation(conversationId);

        // Only generate a title when the conversation has its default title
        if ("New Chat".equalsIgnoreCase(conversation.getTitle())) {

            String title = generateConversationTitle(message);

            conversation.setTitle(title);

            conversation.setUpdatedAt(Instant.now());

            conversationRepository.save(conversation);

            log.info("Conversation title generated: {}", title);
        }
    }

    public Page<Conversation> searchMyConversations(
            String keyword,
            Pageable pageable) {

        String userId = getCurrentUserId();

        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException(
                    "Search keyword cannot be empty");
        }

        return conversationRepository
                .findByUserIdAndTitleContainingIgnoreCase(
                        userId,
                        keyword.trim(),
                        pageable
                );
    }
}