package com.fstevanovic.userservice.util;

import com.fstevanovic.userservice.dto.UserRequest;
import com.fstevanovic.userservice.dto.UserResponse;
import com.fstevanovic.userservice.entity.User;

import java.time.LocalDateTime;

public class UserGenerator {

    public static User testAdmin() {
        return new User(
                1L,
                "Admin",
                "admin",
                "secret123",
                "admin@test.com",
                "male",
                LocalDateTime.of(2024, 1, 1, 12, 0, 0),
                LocalDateTime.of(2024, 1, 1, 12, 0, 0),
                "admin"
        );
    }

    public static User testUser() {
        return new User(
                2L,
                "John Doe",
                "john.doe",
                "secret123",
                "john.doe@test.com",
                "male",
                LocalDateTime.of(2024, 1, 1, 12, 0, 0),
                LocalDateTime.of(2024, 1, 1, 12, 0, 0),
                "user"
        );
    }

    public static UserRequest testUserRequest() {
        return new UserRequest(
                "John Doe",
                "john.doe",
                "secret123",
                "john.doe@test.com",
                "male",
                "user"
        );
    }

    public static UserResponse testUserResponse() {
        return new UserResponse(
                2L,
                "John Doe",
                "john.doe",
                "john.doe@test.com",
                "male",
                LocalDateTime.of(2024, 1, 1, 12, 0, 0),
                LocalDateTime.of(2024, 1, 1, 12, 0, 0),
                "user"
        );
    }
}
