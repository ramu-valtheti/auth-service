package org.amro.gift.auth.config;

import org.amro.gift.auth.constants.Constants;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;


import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;



public class SecurityConfigTest {

    private final SecurityConfig securityConfig = new SecurityConfig();

    @Test
    void shouldCreatePasswordEncoder() {

        PasswordEncoder encoder = securityConfig.passwordEncoder();

        assertNotNull(encoder);
    }

    @Test
    void shouldEncodePassword() {

        PasswordEncoder encoder = securityConfig.passwordEncoder();

        String encodedPassword = encoder.encode("password123");

        assertNotNull(encodedPassword);
        assertNotEquals("password123", encodedPassword);

        assertTrue(
                encoder.matches(
                        "password123",
                        encodedPassword
                )
        );
    }

    @Test
    void shouldCreateJwtAuthenticationConverter() {

        JwtAuthenticationConverter converter =
                securityConfig.jwtAuthenticationConverter();

        assertNotNull(converter);
    }

    @Test
    void shouldConvertRoleClaimToAuthority() {

        JwtAuthenticationConverter converter =
                securityConfig.jwtAuthenticationConverter();

        Jwt jwt = new Jwt(
                "token",
                Instant.now(),
                Instant.now().plusSeconds(3600),
                Map.of("alg", "RS256"),
                Map.of(
                        Constants.ROLE,
                        List.of("ADMIN")
                )
        );

        Collection<GrantedAuthority> authorities =
                converter.convert(jwt).getAuthorities();

        authorities.forEach(a ->
                System.out.println(a.getAuthority()));
    }
}
