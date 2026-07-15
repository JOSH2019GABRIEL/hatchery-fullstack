package com.yusbarix.hatchery.controller;

import com.yusbarix.hatchery.dto.user.UserDtos.*;
import com.yusbarix.hatchery.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * All endpoints here require the ADMIN role — enforced globally in
 * {@link com.yusbarix.hatchery.config.SecurityConfig} for the /api/users/** path.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public List<UserResponse> findAll() {
        return userService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterUserRequest request) {
        return userService.register(request);
    }

    @PatchMapping("/{id}")
    public UserResponse updateRoleAndStatus(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        return userService.updateRoleAndStatus(id, request);
    }

    @PostMapping("/{id}/reset-password")
    public void resetPassword(@PathVariable Long id, @Valid @RequestBody ResetPasswordRequest request) {
        userService.resetPassword(id, request);
    }
}
