
package spring_ai_enterprise.DTO;

import java.time.Instant;

public record RagErrorResponse(
        String errorCode,
        String message,
        Instant timestamp
) {}
