package org.amro.gift.auth.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.amro.gift.auth.model.dto.LoginRequest;
import org.amro.gift.auth.model.dto.LoginResponse;
import org.amro.gift.auth.model.dto.RegisterRequest;
import org.amro.gift.auth.model.dto.UserResponse;
import org.amro.gift.auth.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(authService.login(request));
    }
}
