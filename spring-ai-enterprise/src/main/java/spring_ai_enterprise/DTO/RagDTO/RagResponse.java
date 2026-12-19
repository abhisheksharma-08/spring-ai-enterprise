
package spring_ai_enterprise.DTO.RagDTO;

import java.util.List;

public record RagResponse(
        String question,
        String answer,
        List<RagCitation> citations
) {}
