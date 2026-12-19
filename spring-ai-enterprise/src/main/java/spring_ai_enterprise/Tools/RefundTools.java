package spring_ai_enterprise.Tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import spring_ai_enterprise.DTO.RefundStatusResponse;

@Component
public class RefundTools {

    private static final Logger log =
            LoggerFactory.getLogger(RefundTools.class);

    @Tool(description = """
            Retrieve refund status using refund ID and bank ID.
            """)
    public RefundStatusResponse getRefundStatus(
            @ToolParam(description = "Unique refund ID")
            String refundId,

            @ToolParam(description = "Bank identifier")
            String bankId) {

        log.info("Refund status lookup requested");

        if ("bank-a".equalsIgnoreCase(bankId)
                && "REF101".equalsIgnoreCase(refundId)) {

            return new RefundStatusResponse(
                    refundId,
                    bankId,
                    "UNDER_VERIFICATION",
                    "Refund is under verification"
            );
        }

        if ("bank-b".equalsIgnoreCase(bankId)
                && "REF102".equalsIgnoreCase(refundId)) {

            return new RefundStatusResponse(
                    refundId,
                    bankId,
                    "COMPLETED",
                    "Refund has been completed"
            );
        }

        log.warn("Refund not found for supplied identifiers");

        return new RefundStatusResponse(
                refundId,
                bankId,
                "NOT_FOUND",
                "Refund not found for the specified bank"
        );
    }
}