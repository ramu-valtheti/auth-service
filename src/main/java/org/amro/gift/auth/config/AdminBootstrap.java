package org.amro.gift.auth.config;

import org.amro.gift.auth.constants.Constants;
import org.amro.gift.auth.exception.BootstrapAdminConflictException;
import org.amro.gift.auth.exception.BootstrapAdminException;
import org.amro.gift.auth.model.entity.Role;
import org.amro.gift.auth.model.entity.User;
import org.amro.gift.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

@Configuration
public class AdminBootstrap {

    @Bean
    @ConditionalOnProperty(
            name = "app.bootstrap-admin.enabled",
            havingValue = "true")
    CommandLineRunner initializeAdmin(
            UserRepository repository,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap-admin.username}") String username,
            @Value("${app.bootstrap-admin.email}") String email,
            @Value("${app.bootstrap-admin.password}") String password) {

        return args -> {

            if (username.isBlank() || email.isBlank()
                    || password.length() < 8) {
                throw new BootstrapAdminException(Constants.VALID_BOOTSTRAP_ADMIN);
            }

            Optional<User> existing =
                    repository.findByUsername(username);

            if (existing.isPresent()) {
                if (existing.get().getRole() != Role.ADMIN) {
                    throw new BootstrapAdminConflictException(Constants.BOOTSTRAP_ADMIN_CONFLICT);
                }
                return;
            }

            if (repository.existsByEmail(email)) {
                throw new BootstrapAdminConflictException(Constants.BOOTSTRAP_EMAIL_CONFLICT);
            }

            User admin = User.builder()
                    .username(username)
                    .email(email)
                    .password(passwordEncoder.encode(password))
                    .role(Role.ADMIN)
                    .build();

            repository.save(admin);
        };
    }
}
