package spring_ai_enterprise.Services;



import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocumentSearchService {

    private final VectorStore vectorStore;

    public DocumentSearchService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<Document> searchDocuments(
            String query,
            int topK,
            String category,
            String tenantId) {

        SearchRequest.Builder requestBuilder = SearchRequest.builder()
                .query(query)
                .topK(topK)
                .similarityThreshold(0.5);

        FilterExpressionBuilder filterBuilder =
                new FilterExpressionBuilder();

        requestBuilder.filterExpression(
                filterBuilder.eq("tenantId", tenantId).build()
        );

        if (category != null && !category.isBlank()) {
            requestBuilder.filterExpression(
                    filterBuilder.and(
                            filterBuilder.eq("tenantId", tenantId),
                            filterBuilder.eq("category", category)
                    ).build()
            );
        }

        return vectorStore.similaritySearch(requestBuilder.build());
    }
}
