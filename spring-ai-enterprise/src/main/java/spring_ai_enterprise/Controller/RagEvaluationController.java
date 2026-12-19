package spring_ai_enterprise.Controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import spring_ai_enterprise.DTO.RagDTO.RagEvaluationBatchRequest;
import spring_ai_enterprise.DTO.RagDTO.RagEvaluationBatchResult;
import spring_ai_enterprise.DTO.RagDTO.RagEvaluationRequest;
import spring_ai_enterprise.DTO.RagDTO.RagEvaluationResult;
import spring_ai_enterprise.Services.RagService.RagEvaluationService;

@RestController
@RequestMapping("/api/rag/evaluation")
public class RagEvaluationController {

    private final RagEvaluationService ragEvaluationService;

    public RagEvaluationController(
            RagEvaluationService ragEvaluationService) {
        this.ragEvaluationService = ragEvaluationService;
    }

    @PostMapping
    public RagEvaluationResult evaluate(
            @Valid @RequestBody RagEvaluationRequest request) {

        return ragEvaluationService.evaluate(request);
    }

    // NEW: Batch evaluation endpoint
    @PostMapping("/batch")
    public RagEvaluationBatchResult evaluateBatch(
            @Valid @RequestBody RagEvaluationBatchRequest request) {

        return ragEvaluationService.evaluateBatch(request);
    }
}