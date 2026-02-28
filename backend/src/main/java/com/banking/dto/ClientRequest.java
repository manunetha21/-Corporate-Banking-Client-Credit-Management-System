package com.banking.dto;

import com.banking.model.Client;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class ClientRequest {
    @NotBlank(message = "Company name is required")
    private String companyName;
    
    @NotBlank(message = "Industry is required")
    private String industry;
    
    @NotBlank(message = "Address is required")
    private String address;
    
    @Valid
    @NotNull(message = "Primary contact is required")
    private PrimaryContactDto primaryContact;
    
    @NotNull(message = "Annual turnover is required")
    @Positive(message = "Annual turnover must be positive")
    private Double annualTurnover;
    
    private Boolean documentsSubmitted;
    
    @Data
    public static class PrimaryContactDto {
        @NotBlank(message = "Contact name is required")
        private String name;
        
        @NotBlank(message = "Contact email is required")
        @Email(message = "Contact email must be valid")
        private String email;
        
        @NotBlank(message = "Contact phone is required")
        private String phone;
    }
}
