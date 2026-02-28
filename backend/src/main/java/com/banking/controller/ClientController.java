package com.banking.controller;

import com.banking.dto.ClientRequest;
import com.banking.model.Client;
import com.banking.service.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ClientController {
    
    private final ClientService clientService;
    
    @PostMapping("/rm/clients")
    @PreAuthorize("hasRole('RM')")
    public ResponseEntity<Client> createClient(@Valid @RequestBody ClientRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.createClient(request));
    }
    
    @GetMapping("/clients")
    public ResponseEntity<List<Client>> getClients(
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) String industry) {
        if (companyName != null || industry != null) {
            return ResponseEntity.ok(clientService.searchClients(companyName, industry));
        }
        return ResponseEntity.ok(clientService.getClients());
    }
    
    @GetMapping("/clients/{id}")
    public ResponseEntity<Client> getClientById(@PathVariable String id) {
        return ResponseEntity.ok(clientService.getClientById(id));
    }
    
    @PutMapping("/clients/{id}")
    @PreAuthorize("hasRole('RM')")
    public ResponseEntity<Client> updateClient(
            @PathVariable String id,
            @Valid @RequestBody ClientRequest request) {
        return ResponseEntity.ok(clientService.updateClient(id, request));
    }
}
