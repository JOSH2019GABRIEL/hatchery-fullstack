package com.yusbarix.hatchery.service;

import com.yusbarix.hatchery.dto.user.UserDtos.RegisterUserRequest;
import com.yusbarix.hatchery.dto.user.UserDtos.ResetPasswordRequest;
import com.yusbarix.hatchery.dto.user.UserDtos.UpdateUserRequest;
import com.yusbarix.hatchery.dto.user.UserDtos.UserResponse;
import com.yusbarix.hatchery.exception.BadRequestException;
import com.yusbarix.hatchery.exception.ResourceNotFoundException;
import com.yusbarix.hatchery.model.Role;
import com.yusbarix.hatchery.model.User;
import com.yusbarix.hatchery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UserResponse> findAll() {
        return userRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public UserResponse register(RegisterUserRequest request) {
        if (userRepository.existsByUsername(request.getUsername().trim())) {
            throw new BadRequestException("Username already exists");
        }
        User user = new User();
        user.setUsername(request.getUsername().trim());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName().trim());
        user.setRole(request.getRole());
        user.setActive(true);
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateRoleAndStatus(Long userId, UpdateUserRequest request) {
        User user = findEntity(userId);

        boolean wouldRemoveLastAdmin = user.isAdmin() && user.isActive() &&
                (request.getRole() != Role.ADMIN || !request.getActive()) &&
                userRepository.countByRoleAndActiveTrue(Role.ADMIN) <= 1;
        if (wouldRemoveLastAdmin) {
            throw new BadRequestException(
                    "This is the last active administrator account. Promote another user to Admin first.");
        }

        user.setRole(request.getRole());
        user.setActive(request.getActive());
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public void resetPassword(Long userId, ResetPasswordRequest request) {
        User user = findEntity(userId);
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    private User findEntity(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    private UserResponse toResponse(User u) {
        return new UserResponse(u.getId(), u.getUsername(), u.getFullName(), u.getRole(), u.isActive(), u.getCreatedAt());
    }
}
