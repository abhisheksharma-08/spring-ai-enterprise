package spring_ai_enterprise.DTO;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateApprovalRequest(

        @NotBlank(message = "Operation type is required")
        String operationType,

        @NotBlank(message = "Reference ID is required")
        String referenceId,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
        BigDecimal amount,

        @NotBlank(message = "Description is required")
        @Size(max = 250, message = "Description cannot exceed 250 characters")
        String description

) {}