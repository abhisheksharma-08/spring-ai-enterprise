package spring_ai_enterprise.DTO;

import jakarta.validation.constraints.NotBlank;

public record DocumentIngestionRequest(

        @NotBlank(message = "External document ID cannot be empty")
        String externalDocumentId,

        @NotBlank(message = "Content cannot be empty")
        String content,

        @NotBlank(message = "Category cannot be empty")
        String category,

        @NotBlank(message = "Tenant ID cannot be empty")
        String tenantId,

        String source

) {}