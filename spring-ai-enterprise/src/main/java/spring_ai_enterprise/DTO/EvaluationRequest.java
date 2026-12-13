
package spring_ai_enterprise.DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record EvaluationRequest(

        @NotBlank
        String query,

        @NotBlank
        String tenantId,

        @NotEmpty
        List<String> expectedRelevantDocumentIds,

        @Min(1)
        @Max(20)
        int topK
) {}
