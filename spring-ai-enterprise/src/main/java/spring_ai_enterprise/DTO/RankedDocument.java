
package spring_ai_enterprise.DTO;

public record RankedDocument(
        String id,
        int relevanceScore,
        String reason
) {}
