package org.amro.gift.auth.service;

import lombok.RequiredArgsConstructor;
import org.amro.gift.auth.constants.Constants;
import org.amro.gift.auth.exception.LastAdminRemovalException;
import org.amro.gift.auth.exception.ResourceNotFoundException;
import org.amro.gift.auth.model.dto.UpdateRoleRequest;
import org.amro.gift.auth.model.dto.UserResponse;
import org.amro.gift.auth.model.entity.Role;
import org.amro.gift.auth.model.entity.User;
import org.amro.gift.auth.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException( Constants.ID_NOT_FOUND +id));

        return UserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse updateRole(Long userId, UpdateRoleRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(Constants.ID_NOT_FOUND+ userId));

        // Protect the last ADMIN account.
        if (user.getRole() == Role.ADMIN && request.role() != Role.ADMIN) {

            long adminCount = userRepository.findAll()
                    .stream()
                    .filter(u -> u.getRole() == Role.ADMIN)
                    .count();

            if (adminCount <= 1) {
                throw new LastAdminRemovalException(Constants.LAST_ADMIN);
            }
        }

        user.setRole(request.role());

        return UserResponse.from(userRepository.save(user));
    }
}
