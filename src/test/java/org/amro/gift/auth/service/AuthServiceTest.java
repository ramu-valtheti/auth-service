package org.amro.gift.auth.service;

import org.amro.gift.auth.exception.UnauthorizedException;
import org.amro.gift.auth.exception.UserAlreadyExistsException;
import org.amro.gift.auth.model.dto.LoginRequest;
import org.amro.gift.auth.model.dto.LoginResponse;
import org.amro.gift.auth.model.dto.RegisterRequest;
import org.amro.gift.auth.model.dto.UserResponse;
import org.amro.gift.auth.model.entity.Role;
import org.amro.gift.auth.model.entity.User;
import org.amro.gift.auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldRegisterSuccessfully() {

        RegisterRequest request =
                new RegisterRequest(
                        "john",
                        "john@test.com",
                        "password123"
                );

        User savedUser = User.builder()
                .id(1L)
                .username("john")
                .email("john@test.com")
                .password("encodedPassword")
                .role(Role.USER)
                .build();

        when(userRepository.existsByUsername("john"))
                .thenReturn(false);

        when(userRepository.existsByEmail("john@test.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        UserResponse response =
                authService.register(request);

        assertNotNull(response);

        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenUsernameExists() {

        RegisterRequest request =
                new RegisterRequest(
                        "john",
                        "john@test.com",
                        "password123"
                );

        when(userRepository.existsByUsername("john"))
                .thenReturn(true);

        assertThrows(
                UserAlreadyExistsException.class,
                () -> authService.register(request)
        );
    }

    @Test
    void shouldThrowExceptionWhenEmailExists() {

        RegisterRequest request =
                new RegisterRequest(
                        "john",
                        "john@test.com",
                        "password123"
                );

        when(userRepository.existsByUsername("john"))
                .thenReturn(false);

        when(userRepository.existsByEmail("john@test.com"))
                .thenReturn(true);

        assertThrows(
                UserAlreadyExistsException.class,
                () -> authService.register(request)
        );
    }

    @Test
    void shouldLoginSuccessfully() {

        LoginRequest request =
                new LoginRequest(
                        "john",
                        "password123"
                );

        User user = User.builder()
                .id(1L)
                .username("john")
                .password("encodedPassword")
                .role(Role.USER)
                .build();

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "password123",
                "encodedPassword"))
                .thenReturn(true);

        when(jwtService.generateToken(user))
                .thenReturn("jwt-token");

        LoginResponse response =
                authService.login(request);

        assertNotNull(response);
        assertEquals("jwt-token", response.accessToken());
    }

    @Test
    void shouldThrowExceptionWhenUsernameNotFound() {

        LoginRequest request =
                new LoginRequest(
                        "john",
                        "password123"
                );

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.empty());

        assertThrows(
                UnauthorizedException.class,
                () -> authService.login(request)
        );
    }

    @Test
    void shouldThrowExceptionWhenPasswordIsInvalid() {

        LoginRequest request =
                new LoginRequest(
                        "john",
                        "password123"
                );

        User user = User.builder()
                .id(1L)
                .username("john")
                .password("encodedPassword")
                .role(Role.USER)
                .build();

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "password123",
                "encodedPassword"))
                .thenReturn(false);

        assertThrows(
                UnauthorizedException.class,
                () -> authService.login(request)
        );
    }
}