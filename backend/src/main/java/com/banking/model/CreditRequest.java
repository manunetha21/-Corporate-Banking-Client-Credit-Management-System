package com.banking.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "creditRequests")
public class CreditRequest {
    @Id
    private String id;
    
    private String clientId;
    private String submittedBy;
    private Double requestAmount;
    private Integer tenureMonths;
    private String purpose;
    
    @Builder.Default
    private Status status = Status.PENDING;
    
    @Builder.Default
    private String remarks = "";
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    public enum Status {
        PENDING,
        APPROVED,
        REJECTED
    }
}
