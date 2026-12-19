package spring_ai_enterprise.DTO;

public record RefundStatusResponse(
        String refundId,
        String bankId,
        String refundStatus,
        String message
) {}