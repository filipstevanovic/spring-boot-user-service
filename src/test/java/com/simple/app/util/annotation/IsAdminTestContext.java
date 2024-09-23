package com.simple.app.util.annotation;

import com.simple.app.entity.User;
import org.springframework.stereotype.Component;

@Component
public class IsAdminTestContext {

    @IsAdmin
    public User testDefaultParams(User user) {
        return user;
    }

    @IsAdmin(userExpression = "user2", errorMessage = "The user within the second parameter is not an admin")
    public User testMultipleParams(User user1, User user2) {
        if (user2 != null) {
            return user2;
        }

        return user1;
    }

    @IsAdmin
    public String testWrongParameterType(String user) {
        return user;
    }

    @IsAdmin(userExpression = "user1")
    public User testWrongParameterName(User user) {
        return user;
    }
}
