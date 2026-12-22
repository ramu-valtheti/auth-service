package org.amro.gift.auth.model.dto;

import org.amro.gift.auth.model.entity.Role;
import org.amro.gift.auth.model.entity.User;

public record UserResponse(

        Long id,

        String username,

        String email,

        Role role
) {

    public static UserResponse from(User user) {

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole()

        );
    }

}
