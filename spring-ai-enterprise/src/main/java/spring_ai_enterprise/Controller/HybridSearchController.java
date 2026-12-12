
package spring_ai_enterprise.Controller;

import org.springframework.web.bind.annotation.*;

import spring_ai_enterprise.DTO.HybridSearchResponse;
import spring_ai_enterprise.Services.HybridSearchService;


import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class HybridSearchController {

    private final HybridSearchService hybridSearchService;

    public HybridSearchController(
            HybridSearchService hybridSearchService) {
        this.hybridSearchService = hybridSearchService;
    }

    @GetMapping("/hybrid-search")
    public List<HybridSearchResponse> hybridSearch(
            @RequestParam String query,
            @RequestParam String tenantId,
            @RequestParam(defaultValue = "5") int topK) {

        if (query.isBlank()) {
            throw new IllegalArgumentException("Query cannot be empty");
        }

        if (tenantId.isBlank()) {
            throw new IllegalArgumentException("Tenant ID cannot be empty");
        }

        if (topK < 1 || topK > 20) {
            throw new IllegalArgumentException(
                    "topK must be between 1 and 20");
        }

        return hybridSearchService.hybridSearch(
                query, tenantId, topK);
    }
}
