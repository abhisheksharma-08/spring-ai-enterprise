package spring_ai_enterprise.Controller;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import spring_ai_enterprise.Services.AIService;
import spring_ai_enterprise.dto.AIRequest;
import spring_ai_enterprise.dto.AIResponse;

@RestController
@RequestMapping("/api/v1/ai")
public class AIController {

    private final AIService aiService;

    public AIController(AIService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/chat")
    public AIResponse chat(
            @Valid @RequestBody AIRequest request) {

        String answer = aiService.generateResponse(
                request.message()
        );

        return new AIResponse(answer);
    }
}
