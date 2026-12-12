package spring_ai_enterprise.DTO;
import jakarta.validation.constraints.NotBlank;

public record AIRequest(
        @NotBlank(message = "Message cannot be empty")
        String message
) {
}
