package com.banking.dto;

import com.banking.model.CreditRequest;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateStatusRequest {
    @NotNull(message = "Status is required")
    private CreditRequest.Status status;
    
    private String remarks;
}
