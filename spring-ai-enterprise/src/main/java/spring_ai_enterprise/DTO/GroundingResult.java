
package spring_ai_enterprise.DTO;

import java.util.List;

public record GroundingResult(
        List<ClaimEvaluation> evaluations
) {}
