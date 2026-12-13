
package spring_ai_enterprise.DTO;

public record ClaimEvaluation(
        String claim,
        String citationId,
        String status,
        String reason
) {}
