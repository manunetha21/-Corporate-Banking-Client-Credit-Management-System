package com.banking.service;

import com.banking.dto.CreditRequestDto;
import com.banking.dto.UpdateStatusRequest;
import com.banking.exception.BadRequestException;
import com.banking.exception.ResourceNotFoundException;
import com.banking.model.Client;
import com.banking.model.CreditRequest;
import com.banking.model.User;
import com.banking.repository.ClientRepository;
import com.banking.repository.CreditRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CreditRequestService {
    
    private final CreditRequestRepository creditRequestRepository;
    private final ClientRepository clientRepository;
    private final AuthService authService;
    
    public CreditRequest createCreditRequest(CreditRequestDto request) {
        User currentUser = authService.getCurrentUser();
        
        if (!currentUser.getRole().equals(User.Role.RM)) {
            throw new BadRequestException("Only Relationship Managers can create credit requests");
        }
        
        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));
        
        if (!client.getRmId().equals(currentUser.getId())) {
            throw new BadRequestException("You can only create credit requests for your own clients");
        }
        
        CreditRequest creditRequest = CreditRequest.builder()
                .clientId(request.getClientId())
                .submittedBy(currentUser.getId())
                .requestAmount(request.getRequestAmount())
                .tenureMonths(request.getTenureMonths())
                .purpose(request.getPurpose())
                .status(CreditRequest.Status.PENDING)
                .remarks("")
                .createdAt(LocalDateTime.now())
                .build();
        
        return creditRequestRepository.save(creditRequest);
    }
    
    public List<CreditRequest> getCreditRequests() {
        User currentUser = authService.getCurrentUser();
        
        if (currentUser.getRole().equals(User.Role.RM)) {
            return creditRequestRepository.findBySubmittedBy(currentUser.getId());
        }
        
        return creditRequestRepository.findAll();
    }
    
    public CreditRequest getCreditRequestById(String id) {
        CreditRequest creditRequest = creditRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Credit request not found with id: " + id));
        
        User currentUser = authService.getCurrentUser();
        if (currentUser.getRole().equals(User.Role.RM) && !creditRequest.getSubmittedBy().equals(currentUser.getId())) {
            throw new BadRequestException("You can only view your own credit requests");
        }
        
        return creditRequest;
    }
    
    public CreditRequest updateCreditRequestStatus(String id, UpdateStatusRequest request) {
        User currentUser = authService.getCurrentUser();
        
        if (!currentUser.getRole().equals(User.Role.ANALYST)) {
            throw new BadRequestException("Only Analysts can update credit request status");
        }
        
        CreditRequest creditRequest = creditRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Credit request not found with id: " + id));
        
        creditRequest.setStatus(request.getStatus());
        creditRequest.setRemarks(request.getRemarks() != null ? request.getRemarks() : "");
        
        return creditRequestRepository.save(creditRequest);
    }
}
