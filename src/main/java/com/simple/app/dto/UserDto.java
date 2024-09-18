package com.simple.app.dto;

import java.time.LocalDateTime;

public record UserDto(
        String name,
        String username,
        String password,
        String email,
        String gender,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        String role) {
}
