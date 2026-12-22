package org.amro.gift.auth.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.amro.gift.auth.constants.Constants;
import org.amro.gift.auth.exception.JwtUserIdNotFoundException;
import org.amro.gift.auth.model.dto.UpdateRoleRequest;
import org.amro.gift.auth.model.dto.UserResponse;
import org.amro.gift.auth.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('ADMIN','USER','DISPATCHER')")
    public ResponseEntity<UserResponse> getMyProfile(@AuthenticationPrincipal Jwt jwt) {

        Long userId = Optional.ofNullable(jwt.getSubject())
                .map(Long::valueOf)
                .orElseThrow(() -> new JwtUserIdNotFoundException(Constants.JWT_USER_ID_NOT_FOUND));

        return ResponseEntity.ok(userService.getUserById(userId));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {

        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> updateRole(@PathVariable Long id, @Valid @RequestBody UpdateRoleRequest request) {

        return ResponseEntity.ok(userService.updateRole(id, request));
    }
}
