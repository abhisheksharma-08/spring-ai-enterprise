package spring_ai_enterprise.Services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import spring_ai_enterprise.DTO.ApprovalResponse;
import spring_ai_enterprise.Entity.ApprovalRequest;
import spring_ai_enterprise.Entity.ApprovalStatus;
import spring_ai_enterprise.Repo.ApprovalRequestRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ApprovalService {

    private static final Logger log =
            LoggerFactory.getLogger(ApprovalService.class);

    private final ApprovalRequestRepository approvalRepository;

    public ApprovalService(ApprovalRequestRepository approvalRepository) {
        this.approvalRepository = approvalRepository;
    }

    // Get authenticated user from JWT.
    private String getCurrentUserId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {

            throw new SecurityException("User is not authenticated");
        }

        return authentication.getName();
    }

    // Create a new approval request.
    public ApprovalResponse createApprovalRequest(
            String operationType,
            String referenceId,
            BigDecimal amount,
            String description) {

        String userId = getCurrentUserId();

        if (operationType == null || operationType.isBlank()) {
            throw new IllegalArgumentException("Operation type is required");
        }

        if (referenceId == null || referenceId.isBlank()) {
            throw new IllegalArgumentException("Reference ID is required");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description is required");
        }


        if (!"REFUND".equalsIgnoreCase(operationType.trim())) {
            throw new IllegalArgumentException(
                    "Only REFUND operations are supported"
            );
        }

        operationType = "REFUND";


        Instant now = Instant.now();

        ApprovalRequest approval = new ApprovalRequest();

        approval.setUserId(userId);
        approval.setOperationType(operationType);
        approval.setReferenceId(referenceId);
        approval.setAmount(amount);
        approval.setDescription(description);
        approval.setStatus(ApprovalStatus.PENDING);
        approval.setCreatedAt(now);
        approval.setExpiresAt(now.plus(15, ChronoUnit.MINUTES));

        ApprovalRequest saved = approvalRepository.save(approval);

        log.info("Approval request created. Approval ID: {}", saved.getId());

        return toResponse(saved);
    }

    public ApprovalResponse approveRequest(String approvalId) {

        String reviewerId = getCurrentUserId();

        ApprovalRequest request = approvalRepository.findById(approvalId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Approval request not found"));

        validateReview(request, reviewerId);

        request.setStatus(ApprovalStatus.APPROVED);
        request.setReviewedBy(reviewerId);
        request.setApprovedAt(Instant.now());

        ApprovalRequest saved = approvalRepository.save(request);

        log.info("Approval request {} approved by {}",
                approvalId, reviewerId);

        return toResponse(saved);
    }

    public ApprovalResponse rejectRequest(String approvalId) {

        String reviewerId = getCurrentUserId();

        ApprovalRequest request = approvalRepository.findById(approvalId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Approval request not found"));

        validateReview(request, reviewerId);

        request.setStatus(ApprovalStatus.REJECTED);
        request.setReviewedBy(reviewerId);
        request.setRejectedAt(Instant.now());

        ApprovalRequest saved = approvalRepository.save(request);

        log.info("Approval request {} rejected by {}",
                approvalId, reviewerId);

        return toResponse(saved);
    }

    private void validateReview(
            ApprovalRequest request,
            String reviewerId) {

        if (request.getUserId().equals(reviewerId)) {
            throw new IllegalArgumentException(
                    "You cannot approve or reject your own request");
        }

        if (request.getStatus() != ApprovalStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending requests can be reviewed");
        }

        if (Instant.now().isAfter(request.getExpiresAt())) {

            request.setStatus(ApprovalStatus.EXPIRED);
            approvalRepository.save(request);

            throw new IllegalStateException(
                    "Approval request has expired");
        }
    }

    // Get all approval requests belonging to authenticated user.
    public List<ApprovalResponse> getMyApprovals() {

        String userId = getCurrentUserId();

        return approvalRepository
                .findAllByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ApprovalResponse toResponse(ApprovalRequest approval) {

        return new ApprovalResponse(
                approval.getId(),
                approval.getOperationType(),
                approval.getReferenceId(),
                approval.getAmount(),
                approval.getDescription(),
                approval.getStatus(),
                approval.getCreatedAt(),
                approval.getExpiresAt(),
                approval.getApprovedAt(),
                approval.getExecutedAt(),
                approval.getReviewedBy(),
                approval.getRejectedAt()
        );
    }
}