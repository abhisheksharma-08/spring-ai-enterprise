package spring_ai_enterprise.DTO.RagDTO;

import java.util.List;

public record RagEvaluationBatchResult(

        int totalCases,
        double averageFaithfulness,
        double averageAnswerRelevance,
        int unsupportedCases,
        List<RagEvaluationResult> results

) {}