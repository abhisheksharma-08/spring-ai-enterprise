
package spring_ai_enterprise.Services.RagService;

import org.springframework.stereotype.Component;
import spring_ai_enterprise.DTO.HybridSearchResponse;

import java.util.List;
import java.util.Map;

@Component
public class RagContextBuilder {

    public String buildContext(
            List<HybridSearchResponse> documents,
            int maxCharacters) {

        if (documents == null || documents.isEmpty()) {
            return "";
        }

        if (maxCharacters <= 0) {
            throw new IllegalArgumentException(
                    "Maximum context characters must be positive");
        }

        StringBuilder context = new StringBuilder();

        for (HybridSearchResponse doc : documents) {

            Map<String, Object> metadata = doc.metadata();

            String category = String.valueOf(
                    metadata.getOrDefault("category", "unknown"));

            String source = String.valueOf(
                    metadata.getOrDefault("source", "unknown"));

            String externalDocumentId = String.valueOf(
                    metadata.getOrDefault("externalDocumentId", doc.id()));

            String documentContext = """

        Citation ID: [%s]
        Document ID: %s
        Category: %s
        Source: %s
        Content: %s

        """.formatted(
                    externalDocumentId,
                    doc.id(),
                    category,
                    source,
                    doc.content()
            );

            // Check whether adding this document exceeds the budget.
            if (context.length() + documentContext.length()
                    > maxCharacters) {
                break;
            }

            context.append(documentContext);
        }

        return context.toString();
    }
}
