package org.amro.gift.auth.repository;

import org.amro.gift.auth.model.entity.Role;
import org.amro.gift.auth.model.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldFindUserByUsername() {

        User user = User.builder()
                .username("admin")
                .email("admin@test.com")
                .password("password")
                .role(Role.ADMIN)
                .build();

        userRepository.save(user);

        Optional<User> result =
                userRepository.findByUsername("admin");

        assertTrue(result.isPresent());
        assertEquals("admin",
                result.get().getUsername());
    }

    @Test
    void shouldReturnEmptyWhenUsernameNotFound() {

        Optional<User> result =
                userRepository.findByUsername("unknown");

        assertFalse(result.isPresent());
    }

    @Test
    void shouldReturnTrueWhenUsernameExists() {

        User user = User.builder()
                .username("admin")
                .email("admin@test.com")
                .password("password")
                .role(Role.ADMIN)
                .build();

        userRepository.save(user);

        assertTrue(
                userRepository.existsByUsername("admin")
        );
    }

    @Test
    void shouldReturnFalseWhenUsernameDoesNotExist() {

        assertFalse(
                userRepository.existsByUsername("unknown")
        );
    }

    @Test
    void shouldReturnTrueWhenEmailExists() {

        User user = User.builder()
                .username("admin")
                .email("admin@test.com")
                .password("password")
                .role(Role.ADMIN)
                .build();

        userRepository.save(user);

        assertTrue(
                userRepository.existsByEmail(
                        "admin@test.com")
        );
    }

    @Test
    void shouldReturnFalseWhenEmailDoesNotExist() {

        assertFalse(
                userRepository.existsByEmail(
                        "unknown@test.com")
        );
    }
}