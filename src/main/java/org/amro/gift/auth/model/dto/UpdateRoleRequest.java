package org.amro.gift.auth.model.dto;

import jakarta.validation.constraints.NotNull;
import org.amro.gift.auth.model.entity.Role;

public record UpdateRoleRequest(
        @NotNull
        Role role) {


}
