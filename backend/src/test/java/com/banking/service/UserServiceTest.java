package com.banking.service;

import com.banking.dto.UserStatusRequest;
import com.banking.exception.ResourceNotFoundException;
import com.banking.model.User;
import com.banking.repository.UserRepository;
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
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id("user-1")
                .username("john")
                .email("john@test.com")
                .active(true)
                .role(User.Role.ADMIN)
                .build();
    }

    /* ========================= GET ALL USERS ========================= */

    @Test
    void getAllUsers_shouldReturnUserList() {
        when(userRepository.findAll()).thenReturn(List.of(user));

        List<User> users = userService.getAllUsers();

        assertNotNull(users);
        assertEquals(1, users.size());
        assertEquals("john", users.get(0).getUsername());
        verify(userRepository).findAll();
    }

    /* ========================= GET USER BY ID ========================= */

    @Test
    void getUserById_shouldReturnUser_whenFound() {
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));

        User result = userService.getUserById("user-1");

        assertNotNull(result);
        assertEquals("john", result.getUsername());
    }

    @Test
    void getUserById_shouldThrowException_whenNotFound() {
        when(userRepository.findById("user-1")).thenReturn(Optional.empty());

        ResourceNotFoundException ex =
                assertThrows(ResourceNotFoundException.class,
                        () -> userService.getUserById("user-1"));

        assertEquals("User not found with id: user-1", ex.getMessage());
    }

    /* ========================= UPDATE USER STATUS ========================= */

    @Test
    void updateUserStatus_shouldUpdateActiveFlag() {
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        UserStatusRequest request = new UserStatusRequest();
        request.setActive(false);

        User updated = userService.updateUserStatus("user-1", request);

        assertNotNull(updated);
        assertFalse(updated.getActive());
        verify(userRepository).save(user);
    }

    @Test
    void updateUserStatus_shouldThrowException_whenUserNotFound() {
        when(userRepository.findById("user-1")).thenReturn(Optional.empty());

        UserStatusRequest request = new UserStatusRequest();
        request.setActive(false);

        assertThrows(ResourceNotFoundException.class,
                () -> userService.updateUserStatus("user-1", request));
    }
}