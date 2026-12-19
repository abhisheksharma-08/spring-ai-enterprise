
package spring_ai_enterprise.Services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import spring_ai_enterprise.DTO.RagDTO.RagErrorResponse;
import spring_ai_enterprise.Services.RagService.RagException;

import java.time.Instant;

@RestControllerAdvice
public class GlobalRagExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalRagExceptionHandler.class);

    @ExceptionHandler(RagException.class)
    public ResponseEntity<RagErrorResponse> handleRagException(
            RagException ex) {

        log.error(
                "RAG failure. Error code: {}",
                ex.getErrorCode(),
                ex
        );

        RagErrorResponse response = new RagErrorResponse(
                ex.getErrorCode().name(),
                ex.getMessage(),
                Instant.now()
        );

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(response);
    }
}
