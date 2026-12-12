package spring_ai_enterprise.Repo;


import org.jspecify.annotations.Nullable;

import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.session.*;
import org.springframework.ai.session.support.SessionEventCodec;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;

public class MongoSessionRepository implements SessionRepository {

    private final MongoTemplate mongoTemplate;

    private final SessionEventCodec eventCodec =
            new SessionEventCodec();

    public MongoSessionRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    // SESSION MAPPING

    private MongoSessionDocument toDocument(Session session) {

        MongoSessionDocument doc = new MongoSessionDocument();

        doc.setId(session.id());
        doc.setCreatedAt(session.createdAt());
        doc.setExpiresAt(session.expiresAt());
        doc.setMetadata(new java.util.HashMap<>(session.metadata()));

        return doc;
    }

    private Session toSession(MongoSessionDocument doc) {

        return Session.builder()
                .id(doc.getId())
                .createdAt(doc.getCreatedAt())
                .expiresAt(doc.getExpiresAt())
                .metadata(doc.getMetadata())
                .build();
    }

    // EVENT MAPPING

    private MongoEventDocument toEventDocument(SessionEvent event) {

        var encoded = eventCodec.encode(event);

        MongoEventDocument doc = new MongoEventDocument();

        doc.setId(event.getId());
        doc.setSessionId(event.getSessionId());
        doc.setTimestamp(event.getTimestamp());

        doc.setEventType(encoded.type().name());

        doc.setMessageType(
                encoded.messageType() == null
                        ? null
                        : encoded.messageType().name()
        );

        doc.setText(encoded.text());
        doc.setPayload(encoded.payload());

        doc.setMetadata(
                new java.util.HashMap<>(event.getMetadata())
        );

        return doc;
    }

    private SessionEvent toSessionEvent(MongoEventDocument doc) {

        var encoded = new SessionEventCodec.EncodedEvent(
                EventType.of(
                        doc.getEventType()
                ),
                doc.getMessageType() == null
                        ? null
                        : MessageType
                        .valueOf(doc.getMessageType()),
                doc.getText(),
                doc.getPayload()
        );

        return eventCodec.decode(encoded)
                .id(doc.getId())
                .sessionId(doc.getSessionId())
                .timestamp(doc.getTimestamp())
                .metadata(doc.getMetadata())
                .build();
    }

    // SAVE SESSION

    @Override
    public Session save(Session session) {

        MongoSessionDocument existing =
                mongoTemplate.findById(
                        session.id(),
                        MongoSessionDocument.class
                );

        if (existing == null) {

            mongoTemplate.insert(toDocument(session));

            return session;
        }

        Query query = Query.query(
                Criteria.where("_id").is(session.id())
        );

        Update update = new Update()
                .set("expiresAt", session.expiresAt())
                .set("metadata", session.metadata());

        mongoTemplate.updateFirst(
                query,
                update,
                MongoSessionDocument.class
        );

        return findById(session.id());
    }

    // SAVE IF ABSENT

    @Override
    public boolean saveIfAbsent(Session session) {

        try {

            mongoTemplate.insert(toDocument(session));

            return true;

        } catch (DuplicateKeyException exception) {

            return false;
        }
    }

    // FIND SESSION

    @Override
    public @Nullable Session findById(String sessionId) {

        MongoSessionDocument doc =
                mongoTemplate.findById(
                        sessionId,
                        MongoSessionDocument.class
                );

        return doc == null ? null : toSession(doc);
    }

    // FIND BY METADATA

    @Override
    public List<Session> findByMetadata(
            String name,
            String value) {

        Query query = Query.query(
                Criteria.where("metadata." + name)
                        .is(value)
        );

        query.with(
                org.springframework.data.domain.Sort
                        .by("createdAt")
                        .ascending()
                        .and(
                                org.springframework.data.domain.Sort
                                        .by("_id")
                                        .ascending()
                        )
        );

        return mongoTemplate.find(
                query,
                MongoSessionDocument.class
        ).stream().map(this::toSession).toList();
    }

    // DELETE SESSION

    @Override
    public void delete(String sessionId) {

        mongoTemplate.remove(
                Query.query(
                        Criteria.where("_id").is(sessionId)
                ),
                MongoSessionDocument.class
        );
    }

    // DELETE EXPIRED SESSIONS

    @Override
    public int deleteExpiredSessions(Instant before) {

        List<MongoSessionDocument> expired =
                mongoTemplate.find(
                        Query.query(
                                Criteria.where("expiresAt").lt(before)
                        ),
                        MongoSessionDocument.class
                );

        int deleted = 0;

        for (MongoSessionDocument doc : expired) {

            Query query = Query.query(
                    Criteria.where("_id").is(doc.getId())
                            .and("expiresAt").lt(before)
            );

            deleted += mongoTemplate.remove(
                    query,
                    MongoSessionDocument.class
            ).getDeletedCount() > 0 ? 1 : 0;
        }

        return deleted;
    }

    // APPEND SINGLE EVENT

    @Override
    public void appendEvent(SessionEvent event) {

        MongoEventDocument eventDoc =
                toEventDocument(event);

        Query query = Query.query(
                Criteria.where("_id").is(event.getSessionId())
                        .and("events.id").ne(event.getId())
        );

        Update update = new Update()
                .push("events", eventDoc)
                .inc("eventVersion", 1);

        var result = mongoTemplate.updateFirst(
                query,
                update,
                MongoSessionDocument.class
        );

        if (result.getModifiedCount() == 0) {

            MongoSessionDocument existing =
                    mongoTemplate.findById(
                            event.getSessionId(),
                            MongoSessionDocument.class
                    );

            if (existing == null) {
                throw new IllegalArgumentException(
                        "Session does not exist: "
                                + event.getSessionId()
                );
            }

            boolean duplicate = existing.getEvents()
                    .stream()
                    .anyMatch(e -> e.getId().equals(event.getId()));

            if (!duplicate) {
                throw new IllegalStateException(
                        "Event could not be appended"
                );
            }
        }
    }

    // APPEND MULTIPLE EVENTS ATOMICALLY

    @Override
    public boolean appendEvents(
            String sessionId,
            List<SessionEvent> events,
            long expectedVersion) {

        if (events == null || events.isEmpty()) {
            throw new IllegalArgumentException(
                    "Events cannot be empty"
            );
        }

        Set<String> ids = new HashSet<>();

        List<MongoEventDocument> documents =
                new ArrayList<>();

        for (SessionEvent event : events) {

            if (!sessionId.equals(event.getSessionId())) {
                throw new IllegalArgumentException(
                        "Event belongs to another session"
                );
            }

            if (!ids.add(event.getId())) {
                throw new IllegalArgumentException(
                        "Duplicate event ID in batch"
                );
            }

            documents.add(toEventDocument(event));
        }

        Query query = Query.query(
                Criteria.where("_id").is(sessionId)
                        .and("eventVersion").is(expectedVersion)
                        .and("events.id").nin(ids)
        );

        Update update = new Update()
                .push("events").each(documents)
                .inc("eventVersion", 1);

        var result = mongoTemplate.updateFirst(
                query,
                update,
                MongoSessionDocument.class
        );

        return result.getModifiedCount() == 1;
    }

    // GET EVENT VERSION

    @Override
    public long getEventVersion(String sessionId) {

        MongoSessionDocument doc =
                mongoTemplate.findById(
                        sessionId,
                        MongoSessionDocument.class
                );

        return doc == null ? 0 : doc.getEventVersion();
    }

    // FIND EVENTS

    @Override
    public List<SessionEvent> findEvents(
            String sessionId,
            EventFilter filter) {

        MongoSessionDocument doc =
                mongoTemplate.findById(
                        sessionId,
                        MongoSessionDocument.class
                );

        if (doc == null) {
            return List.of();
        }

        List<SessionEvent> events = doc.getEvents()
                .stream()
                .map(this::toSessionEvent)
                .toList();

        return filter.apply(events);
    }
}
