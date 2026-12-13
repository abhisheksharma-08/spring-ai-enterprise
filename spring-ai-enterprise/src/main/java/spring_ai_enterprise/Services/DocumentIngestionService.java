package spring_ai_enterprise.Services;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.EmbeddedDocument;
import spring_ai_enterprise.DTO.DocumentIngestionRequest;

import java.util.UUID;
import java.util.List;
import java.util.Map;
import java.nio.charset.StandardCharsets;


@Service
public class DocumentIngestionService {

    private final VectorStore vectorStore;
    private final EmbeddingModel embeddingModel;

    public DocumentIngestionService(
            VectorStore vectorStore,
            EmbeddingModel embeddingModel) {

        this.vectorStore = vectorStore;
        this.embeddingModel = embeddingModel;
    }
    public void updateDocument(
            String documentId,
            String content,
            String category,
            String source) {

        // Qdrant document IDs must be valid UUIDs.
        UUID.fromString(documentId);

        // Updated metadata
        Map<String, Object> metadata = Map.of(
                "category", category,
                "source", source == null ? "manual" : source
        );

        // Create document using the EXISTING ID
        Document document = new Document(
                documentId,
                content,
                metadata
        );

        // Generate a fresh embedding for updated content
        float[] embedding = embeddingModel.embed(content);

        // Replace existing Qdrant record using the same ID
        EmbeddedDocument embeddedDocument =
                new EmbeddedDocument(document, embedding);

        vectorStore.upsert(List.of(embeddedDocument));
    }

    public String ingestDocument(
            String externalDocumentId,
            String content,
            String category,
            String source,
            String tenantId) {

        String actualSource = (source == null || source.isBlank())
                ? "manual"
                : source;

        // Generate the same UUID for the same logical document
        String documentId = UUID.nameUUIDFromBytes(
                ("bank-policy:" + tenantId + ":" + externalDocumentId)
                        .getBytes(StandardCharsets.UTF_8)
        ).toString();

        Map<String, Object> metadata = Map.of(
                "tenantId", tenantId,
                "externalDocumentId", externalDocumentId,
                "category", category,
                "source", actualSource
        );

        // Create document with stable ID
        Document document = new Document(
                documentId,
                content,
                metadata
        );

        // Generate embedding
        float[] embedding = embeddingModel.embed(content);

        // Upsert using stable ID
        EmbeddedDocument embeddedDocument =
                new EmbeddedDocument(document, embedding);

        vectorStore.upsert(List.of(embeddedDocument));

        return documentId;
    }

    public void deleteDocument(String documentId) {

        // Validate UUID
        UUID.fromString(documentId);

        // Delete document from Qdrant
        vectorStore.delete(List.of(documentId));
    }

    public List<String> ingestBulkDocuments(
            List<DocumentIngestionRequest> requests) {

        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException(
                    "Document list cannot be empty");
        }

        List<EmbeddedDocument> embeddedDocuments =
                new java.util.ArrayList<>();

        List<String> documentIds =
                new java.util.ArrayList<>();

        for (DocumentIngestionRequest request : requests) {

            if (request.content() == null ||
                    request.content().isBlank()) {
                throw new IllegalArgumentException(
                        "Content cannot be empty");
            }

            if (request.tenantId() == null ||
                    request.tenantId().isBlank()) {
                throw new IllegalArgumentException(
                        "Tenant ID cannot be empty");
            }

            if (request.externalDocumentId() == null ||
                    request.externalDocumentId().isBlank()) {
                throw new IllegalArgumentException(
                        "External document ID cannot be empty");
            }

            String actualSource =
                    (request.source() == null ||
                            request.source().isBlank())
                            ? "manual" : request.source();

            String documentId = UUID.nameUUIDFromBytes(
                    ("bank-policy:" + request.tenantId() + ":" +
                            request.externalDocumentId())
                            .getBytes(StandardCharsets.UTF_8)
            ).toString();

            Map<String, Object> metadata = Map.of(
                    "tenantId", request.tenantId(),
                    "externalDocumentId", request.externalDocumentId(),
                    "category", request.category(),
                    "source", actualSource
            );

            Document document = new Document(
                    documentId,
                    request.content(),
                    metadata
            );

            float[] embedding =
                    embeddingModel.embed(request.content());

            embeddedDocuments.add(
                    new EmbeddedDocument(document, embedding));

            documentIds.add(documentId);
        }

        vectorStore.upsert(embeddedDocuments);

        return documentIds;
    }


}