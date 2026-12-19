package spring_ai_enterprise.DTO.RagDTO;

import jakarta.validation.constraints.NotBlank;

public record RagEvaluationRequest(

        @NotBlank
        String question,

        @NotBlank
        String answer,

        @NotBlank
        String context

) {}