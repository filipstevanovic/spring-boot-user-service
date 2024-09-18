package com.simple.app.util;

import com.simple.app.dto.UserDto;

public class UserGenerator {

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
