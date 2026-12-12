package spring_ai_enterprise.Repo;




import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Document(collection = "ai_sessions")
public class MongoSessionDocument {

    @Id
    private String id;

    private Instant createdAt;
    private Instant expiresAt;

    private Map<String, Object> metadata = new HashMap<>();

    private long eventVersion;

    private List<MongoEventDocument> events = new ArrayList<>();

    public MongoSessionDocument() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }

    public long getEventVersion() { return eventVersion; }
    public void setEventVersion(long eventVersion) {
        this.eventVersion = eventVersion;
    }

    public List<MongoEventDocument> getEvents() {
        return events;
    }

    public void setEvents(List<MongoEventDocument> events) {
        this.events = events;
    }
}
