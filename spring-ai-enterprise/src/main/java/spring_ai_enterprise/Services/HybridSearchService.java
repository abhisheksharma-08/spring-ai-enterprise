
package spring_ai_enterprise.Services;



import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import spring_ai_enterprise.DTO.HybridSearchResponse;

import java.util.List;
import java.util.Map;

@Service
public class HybridSearchService {

    private final EmbeddingModel embeddingModel;
    private final RestClient qdrantClient;
    private final ObjectMapper objectMapper;

    public HybridSearchService(
            EmbeddingModel embeddingModel,
            @Qualifier("qdrantRestClient") RestClient qdrantClient,
            ObjectMapper objectMapper) {

        this.embeddingModel = embeddingModel;
        this.qdrantClient = qdrantClient;
        this.objectMapper = objectMapper;
    }

    public List<HybridSearchResponse> hybridSearch(
            String query,
            String tenantId,
            int topK) {

        // 1. Generate dense embedding
        float[] embedding = embeddingModel.embed(query);

        // 2. Apply tenant isolation to both searches
        Map<String, Object> tenantFilter = Map.of(
                "must", List.of(
                        Map.of(
                                "key", "tenantId",
                                "match", Map.of("value", tenantId)
                        )
                )
        );

        // 3. Dense semantic search
        Map<String, Object> denseSearch = Map.of(
                "query", embedding,
                "filter", tenantFilter,
                "limit", 20
        );

        // 4. BM25 keyword search
        Map<String, Object> bm25Search = Map.of(
                "query", Map.of("text", query),
                "using", "doc_content",
                "filter", tenantFilter,
                "limit", 20
        );

        // 5. Combine both searches using RRF
        Map<String, Object> request = Map.of(
                "prefetch", List.of(denseSearch, bm25Search),
                "query", Map.of("fusion", "rrf"),
                "limit", topK,
                "with_payload", true,
                "with_vector", false
        );

        // 6. Execute Qdrant Query API
        JsonNode response = qdrantClient.post()
                .uri("/collections/bank_knowledge/points/query")
                .body(request)
                .retrieve()
                .body(JsonNode.class);


        // 7. Convert Qdrant response into our DTO
        JsonNode points = response.path("result").path("points");

        return objectMapper.convertValue(
                points,
                new TypeReference<List<JsonNode>>() {}
        ).stream().map(point -> {

            JsonNode payload = point.path("payload");

            Map<String, Object> metadata =
                    objectMapper.convertValue(
                            payload,
                            new TypeReference<Map<String, Object>>() {}
                    );

            Object content = metadata.remove("doc_content");

            return new HybridSearchResponse(
                    point.path("id").asText(),
                    point.path("score").asDouble(),
                    content == null ? "" : content.toString(),
                    metadata
            );

        }).toList();
    }
}
