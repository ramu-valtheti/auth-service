package org.amro.gift.auth.controller;
import org.amro.gift.auth.model.dto.LoginRequest;
import org.amro.gift.auth.model.dto.LoginResponse;
import org.amro.gift.auth.model.dto.RegisterRequest;
import org.amro.gift.auth.model.dto.UserResponse;
import org.amro.gift.auth.model.entity.Role;
import org.amro.gift.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    void shouldRegisterUser() {

        RegisterRequest request = new RegisterRequest(
                        "admin",
                        "admin@test.com",
                        "password123"
                );

        UserResponse response = new UserResponse(
                        1L,
                        "admin",
                        "admin@test.com",
                        Role.ADMIN
                );

        when(authService.register(request)).thenReturn(response);

        ResponseEntity<UserResponse> result = authController.register(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());

        assertEquals(response, result.getBody());
    }

    @Test
    void shouldLoginUser() {

        LoginRequest request = new LoginRequest(
                        "admin",
                        "password123"
                );

        LoginResponse response =
                new LoginResponse(
                        "jwt-token",
                        "admin",
                        1L,
                        "ADMIN"
                );

        when(authService.login(request)).thenReturn(response);

        ResponseEntity<LoginResponse> result = authController.login(request);

        assertEquals(HttpStatus.OK, result.getStatusCode());

        assertEquals(response,
                result.getBody());
    }
}
