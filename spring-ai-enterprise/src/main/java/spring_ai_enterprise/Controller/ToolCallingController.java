
package spring_ai_enterprise.Controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import spring_ai_enterprise.DTO.AIRequest;
import spring_ai_enterprise.Services.ToolsService.ToolCallingService;

@RestController
@RequestMapping("/api/tools")
public class ToolCallingController {

    private final ToolCallingService toolCallingService;

    public ToolCallingController(
            ToolCallingService toolCallingService) {
        this.toolCallingService = toolCallingService;
    }

    @PostMapping("/chat")
    public ResponseEntity<String> chat(
            @Valid @RequestBody AIRequest request) {

        String response = toolCallingService.chat(
                request.conversationId(),
                request.message()
        );

        return ResponseEntity.ok(response);
    }
}
