package com.banking.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "clients")
public class Client {
    @Id
    private String id;
    
    private String companyName;
    private String industry;
    private String address;
    private PrimaryContact primaryContact;
    private Double annualTurnover;
    
    @Builder.Default
    private Boolean documentsSubmitted = false;
    
    private String rmId;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PrimaryContact {
        private String name;
        private String email;
        private String phone;
    }
}
