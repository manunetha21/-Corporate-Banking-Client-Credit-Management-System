package com.banking.service;

import com.banking.dto.ClientRequest;
import com.banking.exception.BadRequestException;
import com.banking.exception.ResourceNotFoundException;
import com.banking.model.Client;
import com.banking.model.User;
import com.banking.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientService {
    
    private final ClientRepository clientRepository;
    private final AuthService authService;
    
    public Client createClient(ClientRequest request) {
        User currentUser = authService.getCurrentUser();
        
        if (!currentUser.getRole().equals(User.Role.RM)) {
            throw new BadRequestException("Only Relationship Managers can create clients");
        }
        
        Client client = Client.builder()
                .companyName(request.getCompanyName())
                .industry(request.getIndustry())
                .address(request.getAddress())
                .primaryContact(Client.PrimaryContact.builder()
                        .name(request.getPrimaryContact().getName())
                        .email(request.getPrimaryContact().getEmail())
                        .phone(request.getPrimaryContact().getPhone())
                        .build())
                .annualTurnover(request.getAnnualTurnover())
                .documentsSubmitted(request.getDocumentsSubmitted() != null ? request.getDocumentsSubmitted() : false)
                .rmId(currentUser.getId())
                .build();
        
        return clientRepository.save(client);
    }
    
    public List<Client> getClients() {
        User currentUser = authService.getCurrentUser();
        
        if (currentUser.getRole().equals(User.Role.RM)) {
            return clientRepository.findByRmId(currentUser.getId());
        }
        
        return clientRepository.findAll();
    }
    
    public Client getClientById(String id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));
        
        User currentUser = authService.getCurrentUser();
        if (currentUser.getRole().equals(User.Role.RM) && !client.getRmId().equals(currentUser.getId())) {
            throw new BadRequestException("You can only view your own clients");
        }
        
        return client;
    }
    
    public Client updateClient(String id, ClientRequest request) {
        Client client = getClientById(id);
        User currentUser = authService.getCurrentUser();
        
        if (!client.getRmId().equals(currentUser.getId())) {
            throw new BadRequestException("You can only update your own clients");
        }
        
        client.setCompanyName(request.getCompanyName());
        client.setIndustry(request.getIndustry());
        client.setAddress(request.getAddress());
        client.setPrimaryContact(Client.PrimaryContact.builder()
                .name(request.getPrimaryContact().getName())
                .email(request.getPrimaryContact().getEmail())
                .phone(request.getPrimaryContact().getPhone())
                .build());
        client.setAnnualTurnover(request.getAnnualTurnover());
        client.setDocumentsSubmitted(request.getDocumentsSubmitted() != null ? request.getDocumentsSubmitted() : false);
        
        return clientRepository.save(client);
    }
    
    public List<Client> searchClients(String companyName, String industry) {
        User currentUser = authService.getCurrentUser();
        List<Client> clients;
        
        if (companyName != null && !companyName.isEmpty()) {
            clients = clientRepository.findByCompanyNameContainingIgnoreCase(companyName);
        } else if (industry != null && !industry.isEmpty()) {
            clients = clientRepository.findByIndustryContainingIgnoreCase(industry);
        } else {
            return getClients();
        }
        
        if (currentUser.getRole().equals(User.Role.RM)) {
            return clients.stream()
                    .filter(c -> c.getRmId().equals(currentUser.getId()))
                    .toList();
        }
        
        return clients;
    }
}
