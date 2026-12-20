package spring_ai_enterprise.Workflow;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import spring_ai_enterprise.DTO.TransactionStatusResponse;
import spring_ai_enterprise.Tools.AccountTools;
import spring_ai_enterprise.Tools.TransactionTools;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import spring_ai_enterprise.DTO.ExternalAccountResponse;

@Service
public class RefundWorkflowService {

    private final AccountTools accountTools;
    private final TransactionTools transactionTools;

    public RefundWorkflowService(
            AccountTools accountTools,
            TransactionTools transactionTools) {

        this.accountTools = accountTools;
        this.transactionTools = transactionTools;
    }

    private static final Logger log =
            LoggerFactory.getLogger(RefundWorkflowService.class);

    private final Map<String, RefundWorkflow> workflows =
            new ConcurrentHashMap<>();

    public RefundWorkflow startWorkflow(
            String userId,
            String conversationId) {

        RefundWorkflow workflow =
                new RefundWorkflow(userId, conversationId);

        workflows.put(workflow.getWorkflowId(), workflow);

        log.info("Refund workflow started: {}",
                workflow.getWorkflowId());

        return workflow;
    }

    public RefundWorkflow getWorkflow(String workflowId) {

        RefundWorkflow workflow = workflows.get(workflowId);

        if (workflow == null) {
            throw new IllegalArgumentException(
                    "Workflow not found: " + workflowId);
        }

        return workflow;
    }

    public void updateState(
            String workflowId,
            RefundWorkflowState nextState) {

        RefundWorkflow workflow = getWorkflow(workflowId);

        synchronized (workflow) {

            RefundWorkflowState previousState =
                    workflow.getState();

            workflow.transitionTo(nextState);

            log.info("Workflow {}: {} -> {}",
                    workflowId,
                    previousState,
                    nextState);
        }
    }

    public ExternalAccountResponse validateAccount(
            String workflowId,
            String accountId) {

        RefundWorkflow workflow = getWorkflow(workflowId);

        // Account ID must be assigned before proceeding.
        workflow.setAccountId(accountId);

        try {
            ExternalAccountResponse response =
                    accountTools.checkExternalAccountService(accountId);

            if (response == null
                    || !"ACTIVE".equalsIgnoreCase(response.status())) {

                log.warn(
                        "Account validation failed for workflow {}: {}",
                        workflowId,
                        response == null ? "Empty response" : response.message()
                );

                updateState(workflowId, RefundWorkflowState.FAILED);

                throw new IllegalStateException(
                        "Account validation failed"
                );
            }

            log.info(
                    "Account validated successfully for workflow {}",
                    workflowId
            );

            return response;

        } catch (IOException exception) {

            log.error(
                    "Account service failed for workflow {}",
                    workflowId,
                    exception
            );

            updateState(workflowId, RefundWorkflowState.FAILED);

            throw new IllegalStateException(
                    "Unable to validate account",
                    exception
            );
        }
    }

    public TransactionStatusResponse verifyTransaction(
            String workflowId,
            String transactionId) {

        RefundWorkflow workflow = getWorkflow(workflowId);

        if (workflow.getAccountId() == null
                || workflow.getAccountId().isBlank()) {
            throw new IllegalStateException(
                    "Validate account before checking transaction"
            );
        }

        workflow.setTransactionId(transactionId);

        TransactionStatusResponse response =
                transactionTools.getTransactionStatus(transactionId);

        if (response == null
                || !"COMPLETED".equalsIgnoreCase(
                response.transactionStatus())) {

            log.warn(
                    "Transaction verification failed for workflow {}",
                    workflowId
            );

            updateState(workflowId, RefundWorkflowState.REJECTED);

            throw new IllegalStateException(
                    "Transaction is not completed. Refund workflow cannot proceed."
            );
        }

        log.info(
                "Transaction {} verified for workflow {}",
                transactionId,
                workflowId
        );

        return response;
    }

    public void identifyDuplicate(
            String workflowId,
            boolean duplicate) {

        RefundWorkflow workflow = getWorkflow(workflowId);

        if (workflow.getTransactionId() == null
                || workflow.getTransactionId().isBlank()) {

            throw new IllegalStateException(
                    "Verify a transaction before duplicate identification"
            );
        }

        if (duplicate) {

            updateState(
                    workflowId,
                    RefundWorkflowState.DUPLICATE_IDENTIFIED
            );

            log.info(
                    "Duplicate identified for workflow {}",
                    workflowId
            );

        } else {

            updateState(
                    workflowId,
                    RefundWorkflowState.REJECTED
            );

            log.info(
                    "No duplicate found for workflow {}",
                    workflowId
            );
        }
    }
}