package spring_ai_enterprise.DTO;

import jakarta.validation.constraints.NotBlank;

public record AIRequest(

        @NotBlank(message = "Conversation ID is required")
        String conversationId,

        @NotBlank(message = "Message is required")
        String message

) {}
