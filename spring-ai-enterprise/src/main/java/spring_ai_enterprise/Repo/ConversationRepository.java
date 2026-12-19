package spring_ai_enterprise.Repo;

import org.springframework.data.mongodb.repository.MongoRepository;
import spring_ai_enterprise.Entity.Conversation;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ConversationRepository
        extends MongoRepository<Conversation, String> {

    Page<Conversation> findAllByUserId(
            String userId,
            Pageable pageable
    );
    Page<Conversation> findByUserIdAndTitleContainingIgnoreCase(
            String userId,
            String keyword,
            Pageable pageable
    );



    Optional<Conversation> findByIdAndUserId(
            String id,
            String userId
    );
    List<Conversation> findAllByExpiresAtBefore(Instant now);

    boolean existsByIdAndUserId(
            String id,
            String userId
    );
}