package spring_ai_enterprise.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import spring_ai_enterprise.DTO.ApprovalResponse;
import spring_ai_enterprise.DTO.CreateApprovalRequest;
import spring_ai_enterprise.Services.ApprovalService;

import java.util.List;

@RestController
@RequestMapping("/api/approvals")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService approvalService;

    @PostMapping
    public ResponseEntity<ApprovalResponse> createApproval(
            @Valid @RequestBody CreateApprovalRequest request) {

        ApprovalResponse response = approvalService.createApprovalRequest(
                request.operationType(),
                request.referenceId(),
                request.amount(),
                request.description()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my")
    public ResponseEntity<List<ApprovalResponse>> getMyApprovals() {

        return ResponseEntity.ok(approvalService.getMyApprovals());
    }

    @PostMapping("/{approvalId}/approve")
    @PreAuthorize("hasRole('APPROVER')")
    public ResponseEntity<ApprovalResponse> approveRequest(
            @PathVariable String approvalId) {

        return ResponseEntity.ok(
                approvalService.approveRequest(approvalId)
        );
    }

    @PostMapping("/{approvalId}/reject")
    @PreAuthorize("hasRole('APPROVER')")
    public ResponseEntity<ApprovalResponse> rejectRequest(
            @PathVariable String approvalId) {

        return ResponseEntity.ok(
                approvalService.rejectRequest(approvalId)
        );
    }
}