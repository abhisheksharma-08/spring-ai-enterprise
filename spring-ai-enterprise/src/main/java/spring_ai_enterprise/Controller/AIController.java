package spring_ai_enterprise.Controller;
import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import spring_ai_enterprise.Config.SupportClassification;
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

        Object answer = aiService.generateResponse(
                request.message()
        );

        return new AIResponse(answer);
    }


    @GetMapping(
            value = "/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public Flux<String> stream(
            @RequestParam AIRequest message) {

        return aiService.generateStream(message.message());
    }


    @PostMapping("/session/{sessionId}")
    public ResponseEntity<String> chat(
            @PathVariable String sessionId,
            @RequestBody ChatRequest request) {

        String response = aiService.chat(
                sessionId,
                request.message()
        );

        return ResponseEntity.ok(response);
    }

    public record ChatRequest(String message) {
    }
}
