package org.amro.gift.auth.controller;

import org.amro.gift.auth.model.dto.UpdateRoleRequest;
import org.amro.gift.auth.model.dto.UserResponse;
import org.amro.gift.auth.model.entity.Role;
import org.amro.gift.auth.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @Test
    void shouldGetMyProfile() {

        Jwt jwt = new Jwt(
                "token",
                Instant.now(),
                Instant.now().plusSeconds(3600),
                Map.of("alg", "RS256"),
                Map.of("sub", "1")
        );

        UserResponse response =
                new UserResponse(
                        1L,
                        "admin",
                        "admin@test.com",
                        Role.ADMIN
                );

        when(userService.getUserById(1L))
                .thenReturn(response);

        ResponseEntity<UserResponse> result =
                userController.getMyProfile(jwt);

        assertEquals(200, result.getStatusCode().value());
        assertEquals(response, result.getBody());
    }

    @Test
    void shouldGetAllUsers() {

        UserResponse user1 =
                new UserResponse(
                        1L,
                        "admin",
                        "admin@test.com",
                        Role.ADMIN
                );

        UserResponse user2 =
                new UserResponse(
                        2L,
                        "user",
                        "user@test.com",
                        Role.ADMIN
                );

        List<UserResponse> users =
                List.of(user1, user2);

        when(userService.getAllUsers())
                .thenReturn(users);

        ResponseEntity<List<UserResponse>> result =
                userController.getAllUsers();

        assertEquals(200, result.getStatusCode().value());
        assertEquals(2, result.getBody().size());
    }

    @Test
    void shouldGetUserById() {

        UserResponse response =
                new UserResponse(
                        1L,
                        "admin",
                        "admin@test.com",
                        Role.ADMIN
                );

        when(userService.getUserById(1L))
                .thenReturn(response);

        ResponseEntity<UserResponse> result =
                userController.getUserById(1L);

        assertEquals(200, result.getStatusCode().value());
        assertEquals(response, result.getBody());
    }

    @Test
    void shouldUpdateRole() {

        UpdateRoleRequest request =
                new UpdateRoleRequest( Role.ADMIN);

        UserResponse response =
                new UserResponse(
                        1L,
                        "admin",
                        "admin@test.com",
                        Role.ADMIN
                );

        when(userService.updateRole(1L, request))
                .thenReturn(response);

        ResponseEntity<UserResponse> result =
                userController.updateRole(1L, request);

        assertEquals(200, result.getStatusCode().value());
        assertEquals(response, result.getBody());
    }
}