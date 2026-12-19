
package spring_ai_enterprise.DTO.RagDTO;

import jakarta.validation.constraints.NotBlank;

public record RagRequest(

        @NotBlank(message = "Question cannot be empty")
        String query,

        @NotBlank(message = "Tenant ID cannot be empty")
        String tenantId

) {}
