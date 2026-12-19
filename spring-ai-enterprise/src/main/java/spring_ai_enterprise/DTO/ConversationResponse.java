package spring_ai_enterprise.DTO;

import java.time.Instant;

public record ConversationResponse(
        String conversationId,
        String title,
        Instant createdAt,
        Instant updatedAt
) {}