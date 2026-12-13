
package spring_ai_enterprise.DTO;

import java.util.List;

public record RerankResult(
        List<RankedDocument> rankedDocuments
) {}
