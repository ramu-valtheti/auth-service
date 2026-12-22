package org.amro.gift.auth.service;

import org.amro.gift.auth.model.entity.Role;
import org.amro.gift.auth.model.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @Mock
    private JwtEncoder jwtEncoder;

    @Mock
    private Jwt jwt;

    @Test
    void shouldGenerateToken() {

        JwtService jwtService =
                new JwtService(jwtEncoder, "http://gift-app");

        User user = User.builder()
                .id(1L)
                .username("admin")
                .role(Role.ADMIN)
                .build();

        when(jwtEncoder.encode(any(JwtEncoderParameters.class)))
                .thenReturn(jwt);

        when(jwt.getTokenValue())
                .thenReturn("jwt-token");

        String token = jwtService.generateToken(user);

        assertEquals("jwt-token", token);

        verify(jwtEncoder, times(1))
                .encode(any(JwtEncoderParameters.class));
    }
}