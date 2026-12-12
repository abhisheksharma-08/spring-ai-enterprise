package spring_ai_enterprise.DTO;


import java.util.Map;

public record DocumentSearchResponse(
        String id,
        String content,
        Map<String, Object> metadata
) {}