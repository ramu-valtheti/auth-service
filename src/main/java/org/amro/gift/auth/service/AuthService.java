package org.amro.gift.auth.service;

import lombok.RequiredArgsConstructor;
import org.amro.gift.auth.constants.Constants;
import org.amro.gift.auth.exception.UnauthorizedException;
import org.amro.gift.auth.exception.UserAlreadyExistsException;
import org.amro.gift.auth.model.dto.LoginRequest;
import org.amro.gift.auth.model.dto.LoginResponse;
import org.amro.gift.auth.model.dto.RegisterRequest;
import org.amro.gift.auth.model.dto.UserResponse;
import org.amro.gift.auth.model.entity.Role;
import org.amro.gift.auth.model.entity.User;
import org.amro.gift.auth.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserResponse register(RegisterRequest request) {

        if (userRepository.existsByUsername(request.username())) {
            throw new UserAlreadyExistsException(Constants.USER_ALREADY_EXISTS);
        }

        if (userRepository.existsByEmail(request.email())) {
            throw new UserAlreadyExistsException(Constants.EMAIL_ALREADY_EXISTS);
        }

        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .build();

        User savedUser = userRepository.save(user);
        return UserResponse.from(savedUser);
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        User user = userRepository
                .findByUsername(request.username())
                .orElseThrow(() -> new UnauthorizedException(Constants.INVALID_USERNAME));

        if (!passwordEncoder.matches(
                request.password(), user.getPassword())) {

            throw new UnauthorizedException(Constants.INVALID_PASSWORD);
        }

        String token = jwtService.generateToken(user);
        return new LoginResponse(
                token,
                Constants.JWT_TOKEN_TYPE,
                user.getId(),
                user.getRole().name()
        );
    }
}
