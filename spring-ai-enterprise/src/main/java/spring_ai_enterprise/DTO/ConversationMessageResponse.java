package spring_ai_enterprise.DTO;

import java.time.Instant;

public record ConversationMessageResponse(
        String role,
        String content,
        Instant timestamp
) {}