
package spring_ai_enterprise.Controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import spring_ai_enterprise.DTO.RagDTO.RagRequest;
import spring_ai_enterprise.DTO.RagDTO.RagResponse;
import spring_ai_enterprise.Services.RagService.RagService;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/ask")
    public RagResponse askQuestion(
            @Valid @RequestBody RagRequest request) {

        return ragService.askQuestion(request);
    }
}
