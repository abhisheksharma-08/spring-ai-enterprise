package spring_ai_enterprise.DTO;

public record ToolErrorResponse(
        String errorCode,
        String message,
        boolean retryable
) {}