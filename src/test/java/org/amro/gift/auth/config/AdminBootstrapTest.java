package org.amro.gift.auth.config;

import org.amro.gift.auth.constants.Constants;
import org.amro.gift.auth.exception.BootstrapAdminConflictException;
import org.amro.gift.auth.exception.BootstrapAdminException;
import org.amro.gift.auth.model.entity.Role;
import org.amro.gift.auth.model.entity.User;
import org.amro.gift.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class AdminBootstrapTest {

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private AdminBootstrap adminBootstrap;

    @BeforeEach
    void setUp() {
        adminBootstrap = new AdminBootstrap();
    }

    @Test
    void shouldThrowExceptionWhenBootstrapDataIsInvalid() {

        CommandLineRunner runner = adminBootstrap.initializeAdmin(
                repository,
                passwordEncoder,
                "",
                "admin@test.com",
                "12345678"
        );

        BootstrapAdminException exception =
                assertThrows(BootstrapAdminException.class,
                        () -> runner.run());

        assertEquals(
                Constants.VALID_BOOTSTRAP_ADMIN,
                exception.getMessage()
        );
    }

    @Test
    void shouldNotCreateAdminWhenAdminAlreadyExists() throws Exception {

        User existingAdmin = User.builder()
                .username("admin")
                .role(Role.ADMIN)
                .build();

        when(repository.findByUsername("admin"))
                .thenReturn(Optional.of(existingAdmin));

        CommandLineRunner runner = adminBootstrap.initializeAdmin(
                repository,
                passwordEncoder,
                "admin",
                "admin@test.com",
                "password123"
        );

        runner.run();

        verify(repository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowConflictWhenUsernameExistsWithNonAdminRole() {

        User existingUser = User.builder()
                .username("admin")
                .role(Role.USER)
                .build();

        when(repository.findByUsername("admin"))
                .thenReturn(Optional.of(existingUser));

        CommandLineRunner runner = adminBootstrap.initializeAdmin(
                repository,
                passwordEncoder,
                "admin",
                "admin@test.com",
                "password123"
        );

        BootstrapAdminConflictException exception =
                assertThrows(
                        BootstrapAdminConflictException.class,
                        () -> runner.run()
                );

        assertEquals(
                Constants.BOOTSTRAP_ADMIN_CONFLICT,
                exception.getMessage()
        );
    }

    @Test
    void shouldThrowConflictWhenEmailAlreadyExists() {

        when(repository.findByUsername("admin"))
                .thenReturn(Optional.empty());

        when(repository.existsByEmail("admin@test.com"))
                .thenReturn(true);

        CommandLineRunner runner = adminBootstrap.initializeAdmin(
                repository,
                passwordEncoder,
                "admin",
                "admin@test.com",
                "password123"
        );

        BootstrapAdminConflictException exception =
                assertThrows(
                        BootstrapAdminConflictException.class,
                        () -> runner.run()
                );

        assertEquals(
                Constants.BOOTSTRAP_EMAIL_CONFLICT,
                exception.getMessage()
        );
    }

    @Test
    void shouldCreateAdminSuccessfully() throws Exception {

        when(repository.findByUsername("admin"))
                .thenReturn(Optional.empty());

        when(repository.existsByEmail("admin@test.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        CommandLineRunner runner = adminBootstrap.initializeAdmin(
                repository,
                passwordEncoder,
                "admin",
                "admin@test.com",
                "password123"
        );

        runner.run();

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(repository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        assertEquals("admin", savedUser.getUsername());
        assertEquals("admin@test.com", savedUser.getEmail());
        assertEquals("encodedPassword", savedUser.getPassword());
        assertEquals(Role.ADMIN, savedUser.getRole());
    }

}
