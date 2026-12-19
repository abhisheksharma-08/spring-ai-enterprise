package spring_ai_enterprise.DTO.RagDTO;

public record RagEvaluationResult(

        int faithfulnessScore,

        int answerRelevanceScore,

        boolean hasUnsupportedClaims,

        String explanation

) {}