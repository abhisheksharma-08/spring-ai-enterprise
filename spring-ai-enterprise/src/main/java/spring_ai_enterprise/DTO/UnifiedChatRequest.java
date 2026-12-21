package spring_ai_enterprise.DTO;

import jakarta.validation.constraints.NotBlank;

public record UnifiedChatRequest(

        @NotBlank(message = "Message is required")
        String message

) {
}