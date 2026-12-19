
package spring_ai_enterprise.Services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionEvent;
import org.springframework.ai.session.SessionRepository;
import org.springframework.ai.session.support.SessionEventCodec;
import org.springframework.stereotype.Service;

import spring_ai_enterprise.DTO.ConversationMessageResponse;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ConversationHistoryService {

    private static final Logger log =
            LoggerFactory.getLogger(ConversationHistoryService.class);

    private final SessionRepository sessionRepository;
    private final ConversationService conversationService;

    private final SessionEventCodec eventCodec =
            new SessionEventCodec();

    public ConversationHistoryService(
            SessionRepository sessionRepository,
            ConversationService conversationService) {

        this.sessionRepository = sessionRepository;
        this.conversationService = conversationService;
    }

    public List<ConversationMessageResponse> getConversationHistory(
            String conversationId) {

        // 1. Verify conversation ownership first
        conversationService.getMyConversation(conversationId);

        log.info("Fetching conversation history: {}", conversationId);

        // 2. Retrieve all events from the existing session repository
        List<SessionEvent> events =
                sessionRepository.findEvents(
                        conversationId,
                        EventFilter.all()
                );

        // 3. Convert user and assistant events into response DTOs
        List<ConversationMessageResponse> messages =
                new ArrayList<>();

        for (SessionEvent event : events) {

            var encoded = eventCodec.encode(event);

            MessageType messageType = encoded.messageType();

            if (messageType == null
                    || encoded.text() == null
                    || encoded.text().isBlank()) {
                continue;
            }

            if (messageType != MessageType.USER
                    && messageType != MessageType.ASSISTANT) {
                continue;
            }

            messages.add(
                    new ConversationMessageResponse(
                            messageType.name().toLowerCase(),
                            encoded.text(),
                            event.getTimestamp()
                    )
            );
        }

        // 4. Ensure chronological order
        messages.sort(
                Comparator.comparing(
                        ConversationMessageResponse::timestamp
                )
        );

        log.info(
                "Retrieved {} messages for conversation {}",
                messages.size(),
                conversationId
        );

        return messages;
    }
}
