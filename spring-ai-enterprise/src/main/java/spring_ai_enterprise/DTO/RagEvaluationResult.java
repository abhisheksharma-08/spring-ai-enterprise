package spring_ai_enterprise.DTO;

public record RagEvaluationResult(

        int faithfulnessScore,

        int answerRelevanceScore,

        boolean hasUnsupportedClaims,

        String explanation

) {}