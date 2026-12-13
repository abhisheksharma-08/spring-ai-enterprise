package spring_ai_enterprise.Controller;


import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import spring_ai_enterprise.DTO.DocumentUpdateRequest;
import spring_ai_enterprise.Services.DocumentIngestionService;
import spring_ai_enterprise.Services.DocumentSearchService;
import spring_ai_enterprise.DTO.DocumentIngestionRequest;
import spring_ai_enterprise.DTO.DocumentSearchResponse;
import org.springframework.ai.document.Document;


import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
public class DocumentIngestionController {

    private final DocumentIngestionService ingestionService;

    @Autowired
     DocumentSearchService searchService;

    public DocumentIngestionController(
            DocumentIngestionService ingestionService ) {
        this.ingestionService = ingestionService;

    }

    @PostMapping("/ingest")
    public ResponseEntity<Map<String, String>> ingestDocument(
            @Valid @RequestBody DocumentIngestionRequest request) {

        String documentId = ingestionService.ingestDocument(
                request.externalDocumentId(),
                request.content(),
                request.category(),
                request.source(),
                request.tenantId()
        );

        return ResponseEntity.ok(Map.of(
                "message", "Document successfully stored in Qdrant",
                "documentId", documentId
        ));
    }



    @GetMapping("/search")
    public List<DocumentSearchResponse> searchDocuments(
            @RequestParam String query,
            @RequestParam(defaultValue = "3") int topK,
            @RequestParam(required = false) String category,
            @RequestParam(required = true) String tenantId) {

        if (query.isBlank()) {
            throw new IllegalArgumentException("Query cannot be empty");
        }

        if (topK < 1 || topK > 20) {
            throw new IllegalArgumentException(
                    "topK must be between 1 and 20");
        }

        List<Document> documents =
                searchService.searchDocuments(query, topK, category, tenantId);

        return documents.stream()
                .map(document -> new DocumentSearchResponse(
                        document.getId(),
                        document.getText(),
                        document.getMetadata()
                ))
                .toList();
    }

    @PutMapping("/{documentId}")
    public ResponseEntity<Map<String, String>> updateDocument(
            @PathVariable String documentId,
            @Valid @RequestBody DocumentUpdateRequest request) {

        ingestionService.updateDocument(
                documentId,
                request.content(),
                request.category(),
                request.source()
        );

        return ResponseEntity.ok(
                Map.of("message", "Document updated successfully")
        );
    }

    @DeleteMapping("/{documentId}")
    public ResponseEntity<Map<String, String>> deleteDocument(
            @PathVariable String documentId) {

        ingestionService.deleteDocument(documentId);

        return ResponseEntity.ok(
                Map.of("message", "Document deleted successfully")
        );
    }

    // New bulk-document endpoint
    @PostMapping("/ingest/bulk")
    public List<String> ingestBulkDocuments(
            @RequestBody List<DocumentIngestionRequest> requests) {

        return ingestionService.ingestBulkDocuments(requests);
    }
}
