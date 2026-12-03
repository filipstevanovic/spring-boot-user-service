package com.fstevanovic.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Used for both create and (partial) update. Required fields are enforced only on create, via
 * {@link OnCreate}. The password limit is 72 because BCrypt ignores everything after 72 bytes.
 */
public record UserRequest(
        @NotBlank(groups = OnCreate.class) @Size(max = 200) String name,
        @NotBlank(groups = OnCreate.class) @Size(max = 50) String username,
        @NotBlank(groups = OnCreate.class) @Size(min = 8, max = 72) String password,
        @NotBlank(groups = OnCreate.class) @Email @Size(max = 200) String email,
        @NotBlank(groups = OnCreate.class) @Size(max = 10) String gender,
        @Pattern(regexp = "admin|user", message = "must be 'admin' or 'user'") String role) {
}
