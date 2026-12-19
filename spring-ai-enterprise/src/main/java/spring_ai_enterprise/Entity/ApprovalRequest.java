package spring_ai_enterprise.Entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Document(collection = "approval_requests")
@Getter
@Setter
public class ApprovalRequest {

    @Id
    private String id;

    private String userId;

    private String operationType;

    private String referenceId;

    private BigDecimal amount;

    private String description;

    private ApprovalStatus status;

    private Instant createdAt;

    private Instant expiresAt;

    private Instant approvedAt;

    private Instant executedAt;
    private String reviewedBy;
    private Instant rejectedAt;

    public ApprovalRequest() {
    }

    public ApprovalRequest(
            String id,
            String userId,
            String operationType,
            String referenceId,
            BigDecimal amount,
            String description,
            ApprovalStatus status,
            Instant createdAt,
            Instant expiresAt,
            Instant approvedAt,
            Instant executedAt) {

        this.id = id;
        this.userId = userId;
        this.operationType = operationType;
        this.referenceId = referenceId;
        this.amount = amount;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.approvedAt = approvedAt;
        this.executedAt = executedAt;
    }

    // Generate getters and setters for all fields.
}