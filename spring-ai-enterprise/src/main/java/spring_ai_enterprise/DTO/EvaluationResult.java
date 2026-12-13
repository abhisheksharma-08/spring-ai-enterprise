
package spring_ai_enterprise.DTO;

import java.util.List;

public record EvaluationResult(
        String query,
        int topK,
        int relevantRetrieved,
        int totalRelevant,
        double precisionAtK,
        double recallAtK,
        Integer firstRelevantRank,
        double reciprocalRank,
        List<String> retrievedDocumentIds
) {}
