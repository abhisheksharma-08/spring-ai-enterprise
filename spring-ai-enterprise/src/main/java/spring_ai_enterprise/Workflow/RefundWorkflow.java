package spring_ai_enterprise.Workflow;

import java.time.Instant;
import java.util.UUID;

public class RefundWorkflow {

    private final String workflowId;
    private final String userId;
    private final String conversationId;

    private String accountId;
    private String transactionId;

    private RefundWorkflowState state;

    private final Instant createdAt;
    private Instant updatedAt;

    public RefundWorkflow(String userId, String conversationId) {
        this.workflowId = UUID.randomUUID().toString();
        this.userId = userId;
        this.conversationId = conversationId;
        this.state = RefundWorkflowState.STARTED;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public String getWorkflowId() {
        return workflowId;
    }

    public String getUserId() {
        return userId;
    }

    public String getConversationId() {
        return conversationId;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
        this.accountValidated = false;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public RefundWorkflowState getState() {
        return state;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    private boolean accountValidated = false;

    public boolean isAccountValidated() {
        return accountValidated;
    }

    public void markAccountValidated() {
        this.accountValidated = true;
    }


    public void transitionTo(RefundWorkflowState nextState) {

        if (nextState == null) {
            throw new IllegalArgumentException("State cannot be null");
        }

        boolean allowed = switch (state) {

            case STARTED -> {

                if (nextState == RefundWorkflowState.TRANSACTIONS_RETRIEVED) {
                    validateForTransactionRetrieval();
                    yield true;
                }

                yield nextState == RefundWorkflowState.FAILED;
            }

            case TRANSACTIONS_RETRIEVED ->
                    nextState == RefundWorkflowState.DUPLICATE_IDENTIFIED
                            || nextState == RefundWorkflowState.REJECTED
                            || nextState == RefundWorkflowState.FAILED;

            case DUPLICATE_IDENTIFIED ->
                    nextState == RefundWorkflowState.ELIGIBILITY_VERIFIED
                            || nextState == RefundWorkflowState.REJECTED
                            || nextState == RefundWorkflowState.FAILED;

            case ELIGIBILITY_VERIFIED ->
                    nextState == RefundWorkflowState.PENDING_APPROVAL
                            || nextState == RefundWorkflowState.FAILED;

            case PENDING_APPROVAL ->
                    nextState == RefundWorkflowState.APPROVED
                            || nextState == RefundWorkflowState.REJECTED
                            || nextState == RefundWorkflowState.FAILED;

            case APPROVED ->
                    nextState == RefundWorkflowState.REFUND_PROCESSED
                            || nextState == RefundWorkflowState.FAILED;

            case REFUND_PROCESSED, REJECTED, FAILED -> false;
        };

        if (!allowed) {
            throw new IllegalStateException(
                    "Invalid transition from " + state
                            + " to " + nextState
            );
        }

        this.state = nextState;
        this.updatedAt = Instant.now();
    }

    public void validateForTransactionRetrieval() {

        if (accountId == null || accountId.isBlank()) {
            throw new IllegalStateException(
                    "Account ID is required before retrieving transactions"
            );
        }
    }
}