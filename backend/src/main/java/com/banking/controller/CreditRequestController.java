package com.banking.controller;

import com.banking.dto.CreditRequestDto;
import com.banking.dto.UpdateStatusRequest;
import com.banking.model.CreditRequest;
import com.banking.service.CreditRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/credit-requests")
@RequiredArgsConstructor
public class CreditRequestController {
    
    private final CreditRequestService creditRequestService;
    
    @PostMapping
    @PreAuthorize("hasRole('RM')")
    public ResponseEntity<CreditRequest> createCreditRequest(@Valid @RequestBody CreditRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(creditRequestService.createCreditRequest(request));
    }
    
    @GetMapping
    public ResponseEntity<List<CreditRequest>> getCreditRequests() {
        return ResponseEntity.ok(creditRequestService.getCreditRequests());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<CreditRequest> getCreditRequestById(@PathVariable String id) {
        return ResponseEntity.ok(creditRequestService.getCreditRequestById(id));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ANALYST')")
    public ResponseEntity<CreditRequest> updateCreditRequestStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateStatusRequest request) {
        return ResponseEntity.ok(creditRequestService.updateCreditRequestStatus(id, request));
    }
}
