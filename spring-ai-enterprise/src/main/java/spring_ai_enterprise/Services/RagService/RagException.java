
package spring_ai_enterprise.Services.RagService;

import spring_ai_enterprise.DTO.RagDTO.RagErrorCode;

public class RagException extends RuntimeException {

    private final RagErrorCode errorCode;

    public RagException(
            RagErrorCode errorCode,
            String message,
            Throwable cause) {

        super(message, cause);
        this.errorCode = errorCode;
    }

    public RagException(
            RagErrorCode errorCode,
            String message) {

        super(message);
        this.errorCode = errorCode;
    }

    public RagErrorCode getErrorCode() {
        return errorCode;
    }
}
