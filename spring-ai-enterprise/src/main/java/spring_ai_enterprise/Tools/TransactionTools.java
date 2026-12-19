package spring_ai_enterprise.Tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import spring_ai_enterprise.DTO.TransactionStatusResponse;

@Component
public class TransactionTools {

    private static final Logger log =
            LoggerFactory.getLogger(TransactionTools.class);

    @Tool(description = """
        Retrieve transaction status using transaction ID.
        """)
    public TransactionStatusResponse getTransactionStatus(
            @ToolParam(description = "Unique transaction ID")
            String transactionId) {

        log.info("Transaction status lookup requested");

        if ("TXN101".equalsIgnoreCase(transactionId)) {

            return new TransactionStatusResponse(
                    transactionId,
                    "COMPLETED",
                    "Transaction completed successfully"
            );
        }

        if ("TXN102".equalsIgnoreCase(transactionId)) {

            return new TransactionStatusResponse(
                    transactionId,
                    "PENDING",
                    "Transaction is pending"
            );
        }

        log.warn("Transaction not found");

        return new TransactionStatusResponse(
                transactionId,
                "NOT_FOUND",
                "Transaction not found"
        );
    }
}