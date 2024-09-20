package com.simple.app.service;

import com.simple.app.entity.User;
import com.simple.app.util.annotation.IsAdmin;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/* This service is made to serve as a proxy
 * (AOP annotations couldn't be proxied when calling from the same method)
 */
@Service
@RequiredArgsConstructor
public class UserService2 {

    @IsAdmin("user")
    public void someAdminAction(User user) {
        System.out.println("Executed by admin, ID - " + user.getId());
    }
}
