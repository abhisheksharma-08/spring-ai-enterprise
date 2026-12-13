
package spring_ai_enterprise.Controller;

import org.springframework.web.bind.annotation.*;

import spring_ai_enterprise.DTO.HybridSearchResponse;
import spring_ai_enterprise.DTO.RankedDocument;
import spring_ai_enterprise.Services.HybridSearchService;
import spring_ai_enterprise.Services.RerankingService;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class RerankedSearchController {

    private final HybridSearchService hybridSearchService;
    private final RerankingService rerankingService;

    public RerankedSearchController(
            HybridSearchService hybridSearchService,
            RerankingService rerankingService) {

        this.hybridSearchService = hybridSearchService;
        this.rerankingService = rerankingService;
    }

    @GetMapping("/reranked-search")
    public List<RankedDocument> testReranking(
            @RequestParam String query,
            @RequestParam String tenantId,
            @RequestParam(defaultValue = "5") int topK) {

        List<HybridSearchResponse> candidates =
                hybridSearchService.hybridSearch(
                        query, tenantId, topK);

        return rerankingService.rerank(query, candidates);
    }
}
