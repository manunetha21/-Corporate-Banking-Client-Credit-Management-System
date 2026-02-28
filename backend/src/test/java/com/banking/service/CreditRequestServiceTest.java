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
class CreditRequestServiceTest {

    @Mock
    private CreditRequestRepository creditRequestRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private CreditRequestService creditRequestService;

    private User rmUser;
    private User analystUser;
    private User adminUser;
    private Client client;
    private CreditRequest creditRequest;

    @BeforeEach
    void setUp() {
        rmUser = User.builder()
                .id("rm-1")
                .role(User.Role.RM)
                .build();

        analystUser = User.builder()
                .id("analyst-1")
                .role(User.Role.ANALYST)
                .build();

        adminUser = User.builder()
                .id("admin-1")
                .role(User.Role.ADMIN)
                .build();

        client = Client.builder()
                .id("client-1")
                .rmId("rm-1")
                .build();

        creditRequest = CreditRequest.builder()
                .id("cr-1")
                .clientId("client-1")
                .submittedBy("rm-1")
                .status(CreditRequest.Status.PENDING)
                .build();
    }

    /* ========================= CREATE CREDIT REQUEST ========================= */

    @Test
    void createCreditRequest_shouldCreate_whenRoleIsRM() {
        when(authService.getCurrentUser()).thenReturn(rmUser);
        when(clientRepository.findById("client-1"))
                .thenReturn(Optional.of(client));
        when(creditRequestRepository.save(any(CreditRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreditRequestDto request = buildCreditRequestDto();

        CreditRequest result = creditRequestService.createCreditRequest(request);

        assertNotNull(result);
        assertEquals("client-1", result.getClientId());
        assertEquals("rm-1", result.getSubmittedBy());
        assertEquals(CreditRequest.Status.PENDING, result.getStatus());
    }

    @Test
    void createCreditRequest_shouldThrowException_whenRoleIsNotRM() {
        when(authService.getCurrentUser()).thenReturn(adminUser);

        CreditRequestDto request = buildCreditRequestDto();

        BadRequestException ex =
                assertThrows(BadRequestException.class,
                        () -> creditRequestService.createCreditRequest(request));

        assertEquals("Only Relationship Managers can create credit requests", ex.getMessage());
    }

    @Test
    void createCreditRequest_shouldThrowException_whenClientNotFound() {
        when(authService.getCurrentUser()).thenReturn(rmUser);
        when(clientRepository.findById("client-1"))
                .thenReturn(Optional.empty());

        CreditRequestDto request = buildCreditRequestDto();

        assertThrows(ResourceNotFoundException.class,
                () -> creditRequestService.createCreditRequest(request));
    }

    @Test
    void createCreditRequest_shouldThrowException_whenClientNotOwnedByRM() {
        when(authService.getCurrentUser()).thenReturn(
                User.builder().id("rm-2").role(User.Role.RM).build()
        );
        when(clientRepository.findById("client-1"))
                .thenReturn(Optional.of(client));

        CreditRequestDto request = buildCreditRequestDto();

        BadRequestException ex =
                assertThrows(BadRequestException.class,
                        () -> creditRequestService.createCreditRequest(request));

        assertEquals("You can only create credit requests for your own clients", ex.getMessage());
    }

    /* ========================= GET CREDIT REQUESTS ========================= */

    @Test
    void getCreditRequests_shouldReturnOnlyOwn_forRM() {
        when(authService.getCurrentUser()).thenReturn(rmUser);
        when(creditRequestRepository.findBySubmittedBy("rm-1"))
                .thenReturn(List.of(creditRequest));

        List<CreditRequest> result = creditRequestService.getCreditRequests();

        assertEquals(1, result.size());
        assertEquals("cr-1", result.get(0).getId());
    }

    @Test
    void getCreditRequests_shouldReturnAll_forAdmin() {
        when(authService.getCurrentUser()).thenReturn(adminUser);
        when(creditRequestRepository.findAll())
                .thenReturn(List.of(creditRequest));

        List<CreditRequest> result = creditRequestService.getCreditRequests();

        assertEquals(1, result.size());
        verify(creditRequestRepository).findAll();
    }

    /* ========================= GET CREDIT REQUEST BY ID ========================= */

    @Test
    void getCreditRequestById_shouldReturn_whenOwnerRM() {
        when(creditRequestRepository.findById("cr-1"))
                .thenReturn(Optional.of(creditRequest));
        when(authService.getCurrentUser()).thenReturn(rmUser);

        CreditRequest result = creditRequestService.getCreditRequestById("cr-1");

        assertNotNull(result);
        assertEquals("cr-1", result.getId());
    }

    @Test
    void getCreditRequestById_shouldThrowException_whenNotFound() {
        when(creditRequestRepository.findById("cr-1"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> creditRequestService.getCreditRequestById("cr-1"));
    }

    @Test
    void getCreditRequestById_shouldThrowException_whenRMAccessingOthers() {
        when(creditRequestRepository.findById("cr-1"))
                .thenReturn(Optional.of(creditRequest));
        when(authService.getCurrentUser()).thenReturn(
                User.builder().id("rm-2").role(User.Role.RM).build()
        );

        BadRequestException ex =
                assertThrows(BadRequestException.class,
                        () -> creditRequestService.getCreditRequestById("cr-1"));

        assertEquals("You can only view your own credit requests", ex.getMessage());
    }

    /* ========================= UPDATE CREDIT REQUEST STATUS ========================= */

    @Test
    void updateCreditRequestStatus_shouldUpdate_whenRoleIsAnalyst() {
        when(authService.getCurrentUser()).thenReturn(analystUser);
        when(creditRequestRepository.findById("cr-1"))
                .thenReturn(Optional.of(creditRequest));
        when(creditRequestRepository.save(any(CreditRequest.class)))
                .thenReturn(creditRequest);

        UpdateStatusRequest request = new UpdateStatusRequest();
        request.setStatus(CreditRequest.Status.APPROVED);
        request.setRemarks("Approved");

        CreditRequest updated =
                creditRequestService.updateCreditRequestStatus("cr-1", request);

        assertEquals(CreditRequest.Status.APPROVED, updated.getStatus());
        assertEquals("Approved", updated.getRemarks());
    }

    @Test
    void updateCreditRequestStatus_shouldThrowException_whenNotAnalyst() {
        when(authService.getCurrentUser()).thenReturn(adminUser);

        UpdateStatusRequest request = new UpdateStatusRequest();
        request.setStatus(CreditRequest.Status.REJECTED);

        BadRequestException ex =
                assertThrows(BadRequestException.class,
                        () -> creditRequestService.updateCreditRequestStatus("cr-1", request));

        assertEquals("Only Analysts can update credit request status", ex.getMessage());
    }

    @Test
    void updateCreditRequestStatus_shouldThrowException_whenCreditRequestNotFound() {
        when(authService.getCurrentUser()).thenReturn(analystUser);
        when(creditRequestRepository.findById("cr-1"))
                .thenReturn(Optional.empty());

        UpdateStatusRequest request = new UpdateStatusRequest();
        request.setStatus(CreditRequest.Status.REJECTED);

        assertThrows(ResourceNotFoundException.class,
                () -> creditRequestService.updateCreditRequestStatus("cr-1", request));
    }

    /* ========================= HELPER ========================= */

    private CreditRequestDto buildCreditRequestDto() {
        CreditRequestDto dto = new CreditRequestDto();
        dto.setClientId("client-1");
        dto.setRequestAmount(5_000_000.0);
        dto.setTenureMonths(24);
        dto.setPurpose("Business Expansion");
        return dto;
    }
}