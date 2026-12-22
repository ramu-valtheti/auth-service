package org.amro.gift.auth.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class JwtConfigTest {

    private JwtConfig jwtConfig;

    private RSAPublicKey publicKey;
    private RSAPrivateKey privateKey;

    @BeforeEach
    void setUp() throws Exception {

        jwtConfig = new JwtConfig();

        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);

        KeyPair keyPair = generator.generateKeyPair();

        publicKey = (RSAPublicKey) keyPair.getPublic();
        privateKey = (RSAPrivateKey) keyPair.getPrivate();
    }

    @Test
    void shouldCreateJwtEncoder() {

        JwtEncoder encoder =
                jwtConfig.jwtEncoder(privateKey, publicKey);

        assertNotNull(encoder);
        assertTrue(encoder instanceof NimbusJwtEncoder);
    }

    @Test
    void shouldCreateJwtDecoder() {

        String issuer = "gift-app";

        JwtDecoder decoder =
                jwtConfig.jwtDecoder(publicKey, issuer);

        assertNotNull(decoder);
        assertTrue(decoder instanceof NimbusJwtDecoder);
    }

    @Test
    void shouldEncodeAndDecodeJwtSuccessfully() {

        JwtEncoder encoder =
                jwtConfig.jwtEncoder(privateKey, publicKey);

        JwtDecoder decoder =
                jwtConfig.jwtDecoder(publicKey, "gift-app");

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("gift-app")
                .subject("admin")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .claim("role", "ADMIN")
                .build();

        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256)
                .build();

        String token = encoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();

        Jwt jwt = decoder.decode(token);

        assertNotNull(jwt);
        assertEquals("admin", jwt.getSubject());
        assertEquals("gift-app", jwt.getClaims().get("iss"));
        assertEquals("ADMIN", jwt.getClaim("role"));
    }

    @Test
    void shouldThrowExceptionForInvalidIssuer() {

        JwtEncoder encoder =
                jwtConfig.jwtEncoder(privateKey, publicKey);

        JwtDecoder decoder =
                jwtConfig.jwtDecoder(publicKey, "gift-app");

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("invalid-issuer")
                .subject("admin")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .build();

        JwsHeader header =
                JwsHeader.with(SignatureAlgorithm.RS256).build();

        String token = encoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();

        assertThrows(
                JwtValidationException.class,
                () -> decoder.decode(token)
        );
    }
}