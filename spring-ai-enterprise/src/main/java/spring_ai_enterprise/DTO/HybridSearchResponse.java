
package spring_ai_enterprise.DTO;

import java.util.Map;

public record HybridSearchResponse(
        String id,
        double score,
        String content,
        Map<String, Object> metadata
) {}
