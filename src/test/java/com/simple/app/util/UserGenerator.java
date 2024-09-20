package com.simple.app.util;

import com.simple.app.dto.UserDto;
import com.simple.app.entity.User;

public class UserGenerator {

    public static User testAdmin() {
        return new User(
                1L,
                "Admin",
                "admin",
                "123123",
                "admin@test.com",
                "male",
                null,
                null,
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
                null,
                null,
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
