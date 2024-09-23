package com.simple.app.util;

import com.simple.app.dto.UserDto;
import com.simple.app.entity.User;

import java.time.LocalDateTime;

public class UserGenerator {

    public static User testAdmin() {
        return new User(
                1L,
                "Admin",
                "admin",
                "123123",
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
                "123123",
                "john.doe@test.com",
                "male",
                LocalDateTime.of(2024, 1, 1, 12, 0, 0),
                LocalDateTime.of(2024, 1, 1, 12, 0, 0),
                "user"
        );
    }

    public static UserDto testUserDto() {
        return new UserDto(
                "John Doe",
                "john.doe",
                "123123",
                "john.doe@test.com",
                "male",
                null,
                null,
                "user"
        );
    }
}
