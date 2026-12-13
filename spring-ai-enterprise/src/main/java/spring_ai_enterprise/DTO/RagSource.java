package spring_ai_enterprise.DTO;

public record RagSource(
        String documentId,
        String category,
        String source
) {}