
package spring_ai_enterprise.Controller;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import spring_ai_enterprise.DTO.EvaluationRequest;
import spring_ai_enterprise.DTO.EvaluationResult;
import spring_ai_enterprise.Services.RetrievalEvaluationService;

@RestController
@RequestMapping("/api/evaluation")
public class RetrievalEvaluationController {

    private final RetrievalEvaluationService evaluationService;

    public RetrievalEvaluationController(
            RetrievalEvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @PostMapping("/hybrid")
    public EvaluationResult evaluateHybridSearch(
            @Valid @RequestBody EvaluationRequest request) {

        return evaluationService.evaluate(request);
    }
}
