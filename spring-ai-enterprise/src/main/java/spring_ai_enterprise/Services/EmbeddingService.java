package spring_ai_enterprise.Services;


import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.google.genai.text.GoogleGenAiTextEmbeddingOptions;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;

    public EmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }


    // Single text with default model configuration
    public float[] generateEmbedding(String text) {
        return embeddingModel.embed(text);
    }

    // Multiple texts with a selected task type
    public List<float[]> generateBatch(
            List<String> texts,
            GoogleGenAiTextEmbeddingOptions.TaskType taskType) {

        GoogleGenAiTextEmbeddingOptions options =
                GoogleGenAiTextEmbeddingOptions.builder()
                        .model("gemini-embedding-001")
                        .taskType(taskType)
                        .build();

        EmbeddingRequest request =
                new EmbeddingRequest(texts, options);

        return embeddingModel.call(request)
                .getResults()
                .stream()
                .map(result -> result.getOutput())
                .toList();
    }


    public int getDimensions() {
        return embeddingModel.dimensions();
    }
}
