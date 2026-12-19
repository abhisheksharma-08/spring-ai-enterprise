package spring_ai_enterprise.DTO.RagDTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record RagEvaluationBatchRequest(

        @NotEmpty
        @Size(max = 20)
        List<@Valid RagEvaluationRequest> cases

) {}