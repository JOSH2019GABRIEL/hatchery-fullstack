package com.yusbarix.hatchery.dto.user;

import com.yusbarix.hatchery.model.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

public class UserDtos {

    @Data
    public static class RegisterUserRequest {
        @NotBlank(message = "Username is required")
        private String username;

        @NotBlank
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;

        @NotBlank(message = "Full name is required")
        private String fullName;

        @NotNull(message = "Role is required")
        private Role role;
    }

    @Data
    public static class UpdateUserRequest {
        @NotNull(message = "Role is required")
        private Role role;

        @NotNull(message = "Active flag is required")
        private Boolean active;
    }

    @Data
    public static class ResetPasswordRequest {
        @NotBlank
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String newPassword;
    }

    @Data
    @AllArgsConstructor
    public static class UserResponse {
        private Long id;
        private String username;
        private String fullName;
        private Role role;
        private boolean active;
        private Instant createdAt;
    }
}
