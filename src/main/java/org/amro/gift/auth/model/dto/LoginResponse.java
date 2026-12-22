package org.amro.gift.auth.model.dto;

public record LoginResponse(
        String accessToken,

        String tokenType,

        Long userId,

        String role
) {
}
