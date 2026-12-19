package spring_ai_enterprise.DTO;

import java.math.BigDecimal;
import java.time.Instant;

import spring_ai_enterprise.Entity.ApprovalStatus;

public record ApprovalResponse(

        String approvalId,

        String operationType,

        String referenceId,

        BigDecimal amount,

        String description,

        ApprovalStatus status,

        Instant createdAt,

        Instant expiresAt,

        Instant approvedAt,

        Instant executedAt,
        String reviewedBy,
        Instant rejectedAt

) {}