package spring_ai_enterprise.Workflow;

public enum RefundWorkflowState {

    STARTED,
    TRANSACTIONS_RETRIEVED,
    DUPLICATE_IDENTIFIED,
    ELIGIBILITY_VERIFIED,
    PENDING_APPROVAL,
    APPROVED,
    REFUND_PROCESSED,
    REJECTED,
    FAILED
}