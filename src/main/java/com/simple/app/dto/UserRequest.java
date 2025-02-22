package com.simple.app.dto;

import org.springframework.lang.NonNull;

public record UserRequest(
        @NonNull String name,
        @NonNull String username,
        @NonNull String password,
        @NonNull String email,
        @NonNull String gender,
        String role) {
}
