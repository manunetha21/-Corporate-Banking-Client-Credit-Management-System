package com.banking.service;

import com.banking.dto.AuthResponse;
import com.banking.dto.LoginRequest;
import com.banking.dto.RegisterRequest;
import com.banking.exception.BadRequestException;
import com.banking.model.User;
import com.banking.repository.UserRepository;
import com.banking.security.JwtTokenProvider;
import com.banking.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider tokenProvider;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
    }
    @Test
    void login_shouldAuthenticateAndReturnAuthResponse() {
        LoginRequest request = new LoginRequest();
        request.setUsername("john");
        request.setPassword("password");

        UserPrincipal userPrincipal = mock(UserPrincipal.class);
        when(userPrincipal.getId()).thenReturn("123");
        when(userPrincipal.getUsername()).thenReturn("john");
        when(userPrincipal.getEmail()).thenReturn("john@test.com");
        when(userPrincipal.getRole()).thenReturn(User.Role.ADMIN.name()); // ✅ FIX

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(userPrincipal, null);

        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(tokenProvider.generateToken(authentication)).thenReturn("jwt-token");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals("john", response.getUsername());
        assertEquals("john@test.com", response.getEmail());
        assertEquals("ADMIN", response.getRole()); // String
        assertEquals("123", response.getUserId());
    }


    /* ========================= REGISTER ========================= */

    @Test
    void register_shouldCreateUserSuccessfully() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("john");
        request.setEmail("john@test.com");
        request.setPassword("password");
        request.setRole(User.Role.RM);

        when(userRepository.existsByUsername("john")).thenReturn(false);
        when(userRepository.existsByEmail("john@test.com")).thenReturn(false);
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");

        User savedUser = User.builder()
                .id("123")
                .username("john")
                .email("john@test.com")
                .password("encodedPassword")
                .role(User.Role.RM)
                .active(true)
                .build();

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("john", response.getUsername());
        assertEquals("john@test.com", response.getEmail());
        assertEquals("RM", response.getRole()); // role.name()
        assertEquals("123", response.getUserId());
    }

    @Test
    void register_shouldThrowExceptionIfUsernameExists() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("john");

        when(userRepository.existsByUsername("john")).thenReturn(true);

        BadRequestException ex =
                assertThrows(BadRequestException.class, () -> authService.register(request));

        assertEquals("Username already exists", ex.getMessage());
    }

    @Test
    void register_shouldThrowExceptionIfEmailExists() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("john");
        request.setEmail("john@test.com");

        when(userRepository.existsByUsername("john")).thenReturn(false);
        when(userRepository.existsByEmail("john@test.com")).thenReturn(true);

        BadRequestException ex =
                assertThrows(BadRequestException.class, () -> authService.register(request));

        assertEquals("Email already exists", ex.getMessage());
    }

    /* ========================= GET CURRENT USER ========================= */

    @Test
    void getCurrentUser_shouldReturnUserWhenAuthenticated() {
        UserPrincipal userPrincipal = mock(UserPrincipal.class);
        when(userPrincipal.getId()).thenReturn("123");

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(userPrincipal, null);

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = User.builder()
                .id("123")
                .username("john")
                .build();

        when(userRepository.findById("123")).thenReturn(Optional.of(user));

        User result = authService.getCurrentUser();

        assertNotNull(result);
        assertEquals("john", result.getUsername());
    }

    @Test
    void getCurrentUser_shouldThrowExceptionWhenNotAuthenticated() {
        SecurityContextHolder.clearContext();

        BadRequestException ex =
                assertThrows(BadRequestException.class, () -> authService.getCurrentUser());

        assertEquals("Not authenticated", ex.getMessage());
    }
}