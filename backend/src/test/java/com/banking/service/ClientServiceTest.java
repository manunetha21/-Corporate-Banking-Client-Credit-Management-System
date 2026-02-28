package com.banking.service;

import com.banking.dto.ClientRequest;
import com.banking.exception.BadRequestException;
import com.banking.exception.ResourceNotFoundException;
import com.banking.model.Client;
import com.banking.model.User;
import com.banking.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private ClientService clientService;

    private User rmUser;
    private User adminUser;
    private ClientRequest clientRequest;
    private Client client;

    @BeforeEach
    void setup() {
        rmUser = User.builder()
                .id("rm-1")
                .username("rmUser")
                .role(User.Role.RM)
                .build();

        adminUser = User.builder()
                .id("admin-1")
                .username("admin")
                .role(User.Role.ADMIN)
                .build();

        // ✅ DTO primary contact (CORRECT)
        ClientRequest.PrimaryContactDto primaryContactDto =
                new ClientRequest.PrimaryContactDto();
        primaryContactDto.setName("John");
        primaryContactDto.setEmail("john@test.com");
        primaryContactDto.setPhone("9999999999");

        clientRequest = new ClientRequest();
        clientRequest.setCompanyName("ABC Corp");
        clientRequest.setIndustry("IT");
        clientRequest.setAddress("Hyderabad");
        clientRequest.setPrimaryContact(primaryContactDto);
        clientRequest.setAnnualTurnover(1_000_000.0);
        clientRequest.setDocumentsSubmitted(true);

        // ✅ ENTITY primary contact (CORRECT)
        Client.PrimaryContact primaryContact =
                Client.PrimaryContact.builder()
                        .name("John")
                        .email("john@test.com")
                        .phone("9999999999")
                        .build();

        client = Client.builder()
                .id("client-1")
                .companyName("ABC Corp")
                .industry("IT")
                .address("Hyderabad")
                .primaryContact(primaryContact)
                .annualTurnover(1_000_000.0)
                .documentsSubmitted(true)
                .rmId("rm-1")
                .build();
    }

    // ================= CREATE CLIENT =================

    @Test
    void createClient_success_whenRM() {
        when(authService.getCurrentUser()).thenReturn(rmUser);
        when(clientRepository.save(any(Client.class))).thenReturn(client);

        Client saved = clientService.createClient(clientRequest);

        assertNotNull(saved);
        assertEquals("ABC Corp", saved.getCompanyName());
        verify(clientRepository).save(any(Client.class));
    }

    @Test
    void createClient_fails_whenNotRM() {
        when(authService.getCurrentUser()).thenReturn(adminUser);

        assertThrows(BadRequestException.class,
                () -> clientService.createClient(clientRequest));
    }

    // ================= GET CLIENTS =================

    @Test
    void getClients_forRM_returnsOnlyOwnClients() {
        when(authService.getCurrentUser()).thenReturn(rmUser);
        when(clientRepository.findByRmId("rm-1")).thenReturn(List.of(client));

        List<Client> result = clientService.getClients();

        assertEquals(1, result.size());
        verify(clientRepository).findByRmId("rm-1");
    }

    @Test
    void getClients_forAdmin_returnsAllClients() {
        when(authService.getCurrentUser()).thenReturn(adminUser);
        when(clientRepository.findAll()).thenReturn(List.of(client));

        List<Client> result = clientService.getClients();

        assertEquals(1, result.size());
        verify(clientRepository).findAll();
    }

    // ================= GET CLIENT BY ID =================

    @Test
    void getClientById_success_whenRM_ownsClient() {
        when(clientRepository.findById("client-1")).thenReturn(Optional.of(client));
        when(authService.getCurrentUser()).thenReturn(rmUser);

        Client result = clientService.getClientById("client-1");

        assertEquals("client-1", result.getId());
    }

    @Test
    void getClientById_fails_whenClientNotFound() {
        when(clientRepository.findById("client-1")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> clientService.getClientById("client-1"));
    }

    @Test
    void getClientById_fails_whenRM_accessesOthersClient() {
        User otherRm = User.builder()
                .id("rm-2")
                .role(User.Role.RM)
                .build();

        when(clientRepository.findById("client-1")).thenReturn(Optional.of(client));
        when(authService.getCurrentUser()).thenReturn(otherRm);

        assertThrows(BadRequestException.class,
                () -> clientService.getClientById("client-1"));
    }

    // ================= UPDATE CLIENT =================

    @Test
    void updateClient_success_whenOwnerRM() {
        when(clientRepository.findById("client-1")).thenReturn(Optional.of(client));
        when(authService.getCurrentUser()).thenReturn(rmUser);
        when(clientRepository.save(any(Client.class))).thenReturn(client);

        Client updated = clientService.updateClient("client-1", clientRequest);

        assertEquals("ABC Corp", updated.getCompanyName());
        verify(clientRepository).save(any(Client.class));
    }

    @Test
    void updateClient_fails_whenNotOwner() {
        User otherRm = User.builder()
                .id("rm-2")
                .role(User.Role.RM)
                .build();

        when(clientRepository.findById("client-1")).thenReturn(Optional.of(client));
        when(authService.getCurrentUser()).thenReturn(otherRm);

        assertThrows(BadRequestException.class,
                () -> clientService.updateClient("client-1", clientRequest));
    }

    // ================= SEARCH CLIENTS =================

    @Test
    void searchClients_byCompanyName_forAdmin() {
        when(authService.getCurrentUser()).thenReturn(adminUser);
        when(clientRepository.findByCompanyNameContainingIgnoreCase("ABC"))
                .thenReturn(List.of(client));

        List<Client> result = clientService.searchClients("ABC", null);

        assertEquals(1, result.size());
    }

    @Test
    void searchClients_filtersForRM() {
        when(authService.getCurrentUser()).thenReturn(rmUser);
        when(clientRepository.findByCompanyNameContainingIgnoreCase("ABC"))
                .thenReturn(List.of(client));

        List<Client> result = clientService.searchClients("ABC", null);

        assertEquals(1, result.size());
        assertEquals("rm-1", result.get(0).getRmId());
    }
}
