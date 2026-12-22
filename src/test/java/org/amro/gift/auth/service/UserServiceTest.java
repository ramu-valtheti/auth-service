package org.amro.gift.auth.service;

import org.amro.gift.auth.exception.LastAdminRemovalException;
import org.amro.gift.auth.exception.ResourceNotFoundException;
import org.amro.gift.auth.model.dto.UpdateRoleRequest;
import org.amro.gift.auth.model.dto.UserResponse;
import org.amro.gift.auth.model.entity.Role;
import org.amro.gift.auth.model.entity.User;
import org.amro.gift.auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldGetUserById() {

        User user = User.builder()
                .id(1L)
                .username("admin")
                .email("admin@test.com")
                .role(Role.ADMIN)
                .build();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        UserResponse response =
                userService.getUserById(1L);

        assertNotNull(response);
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getUserById(1L)
        );
    }

    @Test
    void shouldGetAllUsers() {

        User user1 = User.builder()
                .id(1L)
                .username("admin")
                .email("admin@test.com")
                .role(Role.ADMIN)
                .build();

        User user2 = User.builder()
                .id(2L)
                .username("user")
                .email("user@test.com")
                .role(Role.USER)
                .build();

        when(userRepository.findAll())
                .thenReturn(List.of(user1, user2));

        List<UserResponse> responses =
                userService.getAllUsers();

        assertEquals(2, responses.size());
    }

    @Test
    void shouldUpdateRoleSuccessfully() {

        User user = User.builder()
                .id(2L)
                .username("user")
                .email("user@test.com")
                .role(Role.USER)
                .build();

        UpdateRoleRequest request =
                new UpdateRoleRequest(Role.DISPATCHER);

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(user));

        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        UserResponse response =
                userService.updateRole(2L, request);

        assertNotNull(response);
        assertEquals(Role.DISPATCHER, user.getRole());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingUnknownUser() {

        UpdateRoleRequest request =
                new UpdateRoleRequest(Role.ADMIN);

        when(userRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.updateRole(100L, request)
        );
    }

    @Test
    void shouldThrowExceptionWhenRemovingLastAdmin() {

        User admin = User.builder()
                .id(1L)
                .username("admin")
                .email("admin@test.com")
                .role(Role.ADMIN)
                .build();

        UpdateRoleRequest request = new UpdateRoleRequest(Role.USER);

        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));

        when(userRepository.findAll()).thenReturn(List.of(admin));

        assertThrows(LastAdminRemovalException.class,
                () -> userService.updateRole(1L, request)
        );
    }

    @Test
    void shouldAllowRoleChangeWhenMoreThanOneAdminExists() {

        User admin1 = User.builder()
                .id(1L)
                .username("admin1")
                .email("admin1@test.com")
                .role(Role.ADMIN)
                .build();

        User admin2 = User.builder()
                .id(2L)
                .username("admin2")
                .email("admin2@test.com")
                .role(Role.ADMIN)
                .build();

        UpdateRoleRequest request = new UpdateRoleRequest(Role.USER);

        when(userRepository.findById(1L)).thenReturn(Optional.of(admin1));

        when(userRepository.findAll()).thenReturn(List.of(admin1, admin2));

        when(userRepository.save(any(User.class))).thenReturn(admin1);

        UserResponse response = userService.updateRole(1L, request);

        assertNotNull(response);
        assertEquals(Role.USER, admin1.getRole());
    }
}