package com.simple.app.service;

import com.simple.app.entity.User;
import com.simple.app.util.UserGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class UserServiceAdminTest {

    @Autowired
    private UserService userService;

    @Test
    public void testAdminAction_Success() {
        // Given
        User user = UserGenerator.testAdmin();

        // When/Then
        assertDoesNotThrow(() -> userService.adminAllowedMethod(user));
    }

    @Test
    public void testAdminAction_Failure() {
        // Given
        User user = UserGenerator.testUser();

        // When/Then
        assertThrows(RuntimeException.class, () -> userService.adminAllowedMethod(user));
    }
}