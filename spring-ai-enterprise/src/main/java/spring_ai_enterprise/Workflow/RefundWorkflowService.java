package spring_ai_enterprise.Workflow;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import spring_ai_enterprise.DTO.TransactionStatusResponse;
import spring_ai_enterprise.Services.ToolsService.TransactionService;
import spring_ai_enterprise.Tools.AccountTools;
import spring_ai_enterprise.Tools.TransactionTools;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import spring_ai_enterprise.DTO.ExternalAccountResponse;
import spring_ai_enterprise.DTO.BankTransactionResponse;
import java.util.List;

@Service
public class RefundWorkflowService {

    private final AccountTools accountTools;
    private final TransactionTools transactionTools;
    private final TransactionService transactionService;

    public RefundWorkflowService(
            AccountTools accountTools,
            TransactionTools transactionTools, TransactionService transactionService) {

        this.accountTools = accountTools;
        this.transactionTools = transactionTools;
        this.transactionService = transactionService;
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

        // Store the account ID.
        // This resets accountValidated to false.
        workflow.setAccountId(accountId);

        try {
            // Validate account ownership and fetch account details.
            ExternalAccountResponse response =
                    accountTools.checkExternalAccountService(accountId);

            // Check whether the account exists and is ACTIVE.
            if (response == null
                    || !"ACTIVE".equalsIgnoreCase(response.status())) {

                log.warn(
                        "Account validation failed for workflow {}: {}",
                        workflowId,
                        response == null
                                ? "Empty response"
                                : response.message()
                );

                updateState(workflowId, RefundWorkflowState.FAILED);

                throw new IllegalStateException(
                        response == null
                                ? "Account validation returned an empty response"
                                : response.message()
                );
            }

            // IMPORTANT: Mark account validation as successful.
            workflow.markAccountValidated();

            log.info(
                    "Account validated successfully for workflow {}",
                    workflowId
            );

            return response;

        } catch (IOException exception) {

            log.error(
                    "Account validation service failed for workflow {}",
                    workflowId,
                    exception
            );

            updateState(workflowId, RefundWorkflowState.FAILED);

            throw new IllegalStateException(
                    "Unable to validate account because the banking service failed",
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
    public List<BankTransactionResponse> retrieveTransactions(
            String workflowId) {

        RefundWorkflow workflow = getWorkflow(workflowId);

        if (workflow.getState() != RefundWorkflowState.STARTED) {
            throw new IllegalStateException(
                    "Transactions can only be retrieved after account validation"
            );
        }


        if (!workflow.isAccountValidated()) {
            throw new SecurityException(
                    "Account ownership must be validated before retrieving transactions"
            );
        }

        List<BankTransactionResponse> transactions =
                transactionService.getTransactions(workflow.getAccountId());

        updateState(
                workflowId,
                RefundWorkflowState.TRANSACTIONS_RETRIEVED
        );

        log.info(
                "Retrieved {} transactions for workflow {}",
                transactions.size(),
                workflowId
        );

        return transactions;
    }

    public List<BankTransactionResponse> findDuplicateTransactions(
            String workflowId,
            List<BankTransactionResponse> transactions) {

        RefundWorkflow workflow = getWorkflow(workflowId);

        if (workflow.getState()
                != RefundWorkflowState.TRANSACTIONS_RETRIEVED) {

            throw new IllegalStateException(
                    "Retrieve transactions before checking duplicates"
            );
        }

        List<BankTransactionResponse> duplicates =
                new java.util.ArrayList<>();

        for (int i = 0; i < transactions.size(); i++) {

            BankTransactionResponse first = transactions.get(i);

            if (!"COMPLETED".equalsIgnoreCase(first.status())) {
                continue;
            }

            for (int j = i + 1; j < transactions.size(); j++) {

                BankTransactionResponse second = transactions.get(j);

                if (!"COMPLETED".equalsIgnoreCase(second.status())) {
                    continue;
                }

                boolean sameAccount =
                        first.accountId().equals(second.accountId());

                boolean sameAmount =
                        first.amount().compareTo(second.amount()) == 0;

                boolean sameType =
                        first.type().equalsIgnoreCase(second.type());

                boolean withinFiveMinutes =
                        Duration.between(
                                first.transactionDate(),
                                second.transactionDate()
                        ).abs().toMinutes() <= 5;

                if (sameAccount && sameAmount
                        && sameType && withinFiveMinutes) {

                    duplicates.add(first);
                    duplicates.add(second);
                }
            }
        }

        if (!duplicates.isEmpty()) {

            workflow.setTransactionId(
                    duplicates.get(0).transactionId()
            );

            updateState(
                    workflowId,
                    RefundWorkflowState.DUPLICATE_IDENTIFIED
            );

            log.info(
                    "Identified {} potentially duplicate transactions",
                    duplicates.size()
            );

        } else {

            updateState(
                    workflowId,
                    RefundWorkflowState.REJECTED
            );

            log.info("No duplicate transactions found");
        }

        return duplicates.stream()
                .distinct()
                .toList();
    }

    public boolean verifyRefundEligibility(
            String workflowId,
            List<BankTransactionResponse> duplicates) {

        RefundWorkflow workflow = getWorkflow(workflowId);

        if (workflow.getState()
                != RefundWorkflowState.DUPLICATE_IDENTIFIED) {

            throw new IllegalStateException(
                    "Identify duplicate transactions before checking eligibility"
            );
        }

        if (duplicates == null || duplicates.size() < 2) {
            updateState(workflowId, RefundWorkflowState.REJECTED);
            return false;
        }

        BankTransactionResponse first = duplicates.get(0);
        BankTransactionResponse second = duplicates.get(1);

        boolean eligible =
                first.accountId().equals(second.accountId())
                        && first.amount().compareTo(second.amount()) == 0
                        && "COMPLETED".equalsIgnoreCase(first.status())
                        && "COMPLETED".equalsIgnoreCase(second.status())
                        && "DEBIT".equalsIgnoreCase(first.type())
                        && "DEBIT".equalsIgnoreCase(second.type());

        if (eligible) {

            updateState(
                    workflowId,
                    RefundWorkflowState.ELIGIBILITY_VERIFIED
            );

            log.info(
                    "Refund eligibility verified for workflow {}",
                    workflowId
            );

        } else {

            updateState(
                    workflowId,
                    RefundWorkflowState.REJECTED
            );

            log.warn(
                    "Refund eligibility failed for workflow {}",
                    workflowId
            );
        }

        return eligible;
    }


    public void requestHumanApproval(String workflowId) {

        RefundWorkflow workflow = getWorkflow(workflowId);

        if (workflow.getState()
                != RefundWorkflowState.ELIGIBILITY_VERIFIED) {

            throw new IllegalStateException(
                    "Refund eligibility must be verified first"
            );
        }

        updateState(
                workflowId,
                RefundWorkflowState.PENDING_APPROVAL
        );

        log.info(
                "Refund workflow {} is waiting for human approval",
                workflowId
        );
    }


    public void decideApproval(
            String workflowId,
            boolean approved) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        log.info("Authenticated user: {}",
                authentication.getName());

        log.info("Authenticated authorities: {}",
                authentication.getAuthorities());
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getAuthorities().stream()
                .noneMatch(authority ->
                        authority.getAuthority().equals("ROLE_APPROVER"))) {

            throw new SecurityException(
                    "Only an authorized approver can decide refund approval"
            );
        }

        RefundWorkflow workflow = getWorkflow(workflowId);

        synchronized (workflow) {

            if (workflow.getState()
                    != RefundWorkflowState.PENDING_APPROVAL) {

                throw new IllegalStateException(
                        "Workflow is not waiting for approval"
                );
            }

            RefundWorkflowState nextState = approved
                    ? RefundWorkflowState.APPROVED
                    : RefundWorkflowState.REJECTED;

            updateState(workflowId, nextState);

            log.info(
                    "Refund workflow {} {} by {}",
                    workflowId,
                    approved ? "approved" : "rejected",
                    authentication.getName()
            );
        }
    }
    public void processApprovedRefund(String workflowId) {

        RefundWorkflow workflow = getWorkflow(workflowId);

        synchronized (workflow) {

            if (workflow.getState() != RefundWorkflowState.APPROVED) {
                throw new IllegalStateException(
                        "Refund must be approved before processing"
                );
            }

            log.info(
                    "Processing approved refund for workflow {}",
                    workflowId
            );

            // Mock refund processing
            // Actual bank refund API will be integrated later.

            updateState(
                    workflowId,
                    RefundWorkflowState.REFUND_PROCESSED
            );

            log.info(
                    "Refund processed successfully for workflow {}",
                    workflowId
            );
        }
    }
    public RefundWorkflow startRefundProcess(
            String workflowId,
            String accountId) {

        // 1. Validate account ownership and status
        validateAccount(workflowId, accountId);

        // 2. Retrieve account transactions
        List<BankTransactionResponse> transactions =
                retrieveTransactions(workflowId);

        // 3. Identify potential duplicate transactions
        List<BankTransactionResponse> duplicates =
                findDuplicateTransactions(workflowId, transactions);

        // Stop if no duplicates were found
        if (duplicates.isEmpty()) {
            return getWorkflow(workflowId);
        }

        // 4. Verify refund eligibility
        boolean eligible =
                verifyRefundEligibility(workflowId, duplicates);

        if (!eligible) {
            return getWorkflow(workflowId);
        }

        // 5. Request human approval
        requestHumanApproval(workflowId);

        return getWorkflow(workflowId);
    }

    public RefundWorkflow createAndStartRefundProcess(
            String userId,
            String conversationId,
            String accountId) {

        RefundWorkflow workflow =
                startWorkflow(userId, conversationId);

        return startRefundProcess(
                workflow.getWorkflowId(),
                accountId
        );
    }

    public RefundWorkflow findWorkflowWaitingForAccount(
            String userId,
            String conversationId) {

        return workflows.values()
                .stream()
                .filter(workflow ->
                        workflow.getUserId().equals(userId)
                                && workflow.getConversationId().equals(conversationId)
                                && workflow.getState() == RefundWorkflowState.STARTED
                                && workflow.getAccountId() == null)
                .findFirst()
                .orElse(null);
    }

}