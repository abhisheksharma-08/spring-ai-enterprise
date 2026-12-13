package spring_ai_enterprise.Controller;

import org.springframework.ai.google.genai.text.GoogleGenAiTextEmbeddingOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import spring_ai_enterprise.Services.EmbeddingService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class EmbeddingController {
    @Autowired
    EmbeddingService embeddingService ;

    @PostMapping("/batch")
    public Map<String, Object> generateBatch(
            @RequestBody List<String> texts) {


        List<float[]> vectors =
                embeddingService.generateBatch(
                        texts,
                        GoogleGenAiTextEmbeddingOptions.TaskType.RETRIEVAL_DOCUMENT
                );

        return Map.of(
                "totalTexts", texts.size(),
                "totalVectors", vectors.size(),
                "dimensions", vectors.isEmpty()
                        ? 0 : vectors.get(0).length,
                "embeddings", vectors
        );
    }


}
