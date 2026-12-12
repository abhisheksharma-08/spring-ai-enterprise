package spring_ai_enterprise.DTO;

import jakarta.validation.constraints.NotBlank;

public record EmbeddingRequest(

        @NotBlank(message = "Text cannot be empty")
        String text

) {
}