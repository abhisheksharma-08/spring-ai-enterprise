package spring_ai_enterprise.Services;

import java.time.Instant;
import java.util.List;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import spring_ai_enterprise.Entity.Conversation;
import spring_ai_enterprise.Repo.ConversationRepository;

@Service
public class ConversationCleanupService {

    private static final Logger log =
            LoggerFactory.getLogger(ConversationCleanupService.class);

    private final ConversationRepository conversationRepository;
    private final ConversationService conversationService;

    public ConversationCleanupService(
            ConversationRepository conversationRepository,
            ConversationService conversationService) {
        this.conversationRepository = conversationRepository;
        this.conversationService = conversationService;
    }

    @Scheduled(fixedDelay = 3600000) // Run every hour
     //@Scheduled(fixedDelay = 10000) // for test
     @PostConstruct

    public void deleteExpiredConversations() {

        List<Conversation> expiredConversations =
                conversationRepository.findAllByExpiresAtBefore(Instant.now());

        for (Conversation conversation : expiredConversations) {
            try {
                conversationService.deleteExpiredConversation(conversation.getId());

                log.info("Expired conversation deleted: {}",
                        conversation.getId());

            } catch (Exception exception) {
                log.error("Failed to delete expired conversation: {}",
                        conversation.getId(), exception);
            }
        }
    }
}