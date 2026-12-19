
package spring_ai_enterprise.DTO.RagDTO;

public record RagCitation(
        String documentId,
        String externalDocumentId,
        String category,
        String source
) {}
