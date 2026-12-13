
package spring_ai_enterprise.Services;

import org.springframework.stereotype.Service;

import spring_ai_enterprise.DTO.EvaluationRequest;
import spring_ai_enterprise.DTO.EvaluationResult;
import spring_ai_enterprise.DTO.HybridSearchResponse;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class RetrievalEvaluationService {

    private final HybridSearchService hybridSearchService;

    public RetrievalEvaluationService(
            HybridSearchService hybridSearchService) {
        this.hybridSearchService = hybridSearchService;
    }

    public EvaluationResult evaluate(EvaluationRequest request) {

        // 1. Execute actual hybrid search
        List<HybridSearchResponse> results =
                hybridSearchService.hybridSearch(
                        request.query(),
                        request.tenantId(),
                        request.topK()
                );

        // 2. Collect expected relevant IDs
        Set<String> expectedIds =
                new HashSet<>(
                        request.expectedRelevantDocumentIds()
                );

        // 3. Extract retrieved document IDs
        List<String> retrievedIds = results.stream()
                .map(HybridSearchResponse::id)
                .toList();

        // 4. Count relevant retrieved documents
        int relevantRetrieved = 0;

        for (String id : retrievedIds) {
            if (expectedIds.contains(id)) {
                relevantRetrieved++;
            }
        }

        // 5. Calculate Precision@K
        double precision =
                (double) relevantRetrieved / request.topK();

        // 6. Calculate Recall@K
        double recall =
                (double) relevantRetrieved / expectedIds.size();

        // 7. Find the first relevant document's rank
        Integer firstRelevantRank = null;

        for (int i = 0; i < retrievedIds.size(); i++) {

            if (expectedIds.contains(retrievedIds.get(i))) {
                firstRelevantRank = i + 1;
                break;
            }
        }

        // 8. Calculate reciprocal rank
        double reciprocalRank =
                firstRelevantRank == null
                        ? 0.0
                        : 1.0 / firstRelevantRank;

        return new EvaluationResult(
                request.query(),
                request.topK(),
                relevantRetrieved,
                expectedIds.size(),
                precision,
                recall,
                firstRelevantRank,
                reciprocalRank,
                retrievedIds
        );
    }
}
