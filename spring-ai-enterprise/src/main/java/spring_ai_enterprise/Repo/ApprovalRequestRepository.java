package spring_ai_enterprise.Repo;

import org.springframework.data.mongodb.repository.MongoRepository;
import spring_ai_enterprise.Entity.ApprovalRequest;
import spring_ai_enterprise.Entity.ApprovalStatus;

import java.util.List;
import java.util.Optional;

public interface ApprovalRequestRepository
        extends MongoRepository<ApprovalRequest, String> {

    // Fetch approvals belonging to a particular user.
    List<ApprovalRequest> findAllByUserIdOrderByCreatedAtDesc(
            String userId
    );

    // Fetch a specific approval only if it belongs to that user.
    Optional<ApprovalRequest> findByIdAndUserId(
            String id,
            String userId
    );

    // Find pending approvals that have expired.
    List<ApprovalRequest> findAllByStatusAndExpiresAtBefore(
            ApprovalStatus status,
            java.time.Instant now
    );
}