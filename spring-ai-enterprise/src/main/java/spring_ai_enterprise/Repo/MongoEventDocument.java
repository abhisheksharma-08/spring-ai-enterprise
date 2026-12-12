package spring_ai_enterprise.Repo;


import java.time.Instant;
import java.util.Map;

public class MongoEventDocument {

    private String id;
    private String sessionId;
    private Instant timestamp;

    private String eventType;
    private String messageType;
    private String text;
    private String payload;

    private Map<String, Object> metadata;

    public MongoEventDocument() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getMessageType() { return messageType; }
    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    public String getText() { return text; }
    public void setText(String text) {
        this.text = text;
    }

    public String getPayload() { return payload; }
    public void setPayload(String payload) {
        this.payload = payload;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }
}
