package spring_ai_enterprise.DTO;

import jakarta.validation.constraints.NotBlank;

public record DocumentUpdateRequest(

        @NotBlank(message = "Content cannot be empty")
        String content,

        @NotBlank(message = "Category cannot be empty")
        String category,

        String source
) {}