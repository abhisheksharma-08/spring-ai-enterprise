
package spring_ai_enterprise.Services;

import org.springframework.stereotype.Service;

import java.util.Objects;

import spring_ai_enterprise.DTO.HybridSearchResponse;

import java.util.List;
import java.util.Map;
import java.util.Objects;


@Service
public class RagFallbackService {

    private static final String INSUFFICIENT_INFORMATION =
            "I couldn't find sufficient information in the available "
                    + "banking policy documents to answer your question. "
                    + "Please contact customer support.";

    public String insufficientInformation() {
        return INSUFFICIENT_INFORMATION;
    }


    public List<HybridSearchResponse> useRetrievedCandidates(
            List<HybridSearchResponse> retrievedDocuments,
            String tenantId,
            int maxDocuments) {

        if (retrievedDocuments == null ||
                retrievedDocuments.isEmpty() ||
                maxDocuments <= 0) {

            return List.of();
        }

        return retrievedDocuments.stream()

                // Reject null documents and empty content
                .filter(doc ->
                        doc != null &&
                                doc.content() != null &&
                                !doc.content().isBlank())

                // Only accept documents belonging to this tenant
                .filter(doc -> {

                    Map<String, Object> metadata = doc.metadata();

                    if (metadata == null) {
                        return false;
                    }

                    return Objects.equals(
                            tenantId,
                            String.valueOf(metadata.get("tenantId"))
                    );
                })

                // Keep at most three documents
                .limit(maxDocuments)

                .toList();
    }




}
