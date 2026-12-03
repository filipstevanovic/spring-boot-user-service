package com.fstevanovic.userservice.util.annotation;

import com.fstevanovic.userservice.entity.User;
import com.fstevanovic.userservice.util.UserGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class UserServiceAdminTest {

    @Autowired
    private IsAdminTestContext context;

    @Test
    public void testAdminAction_Success() {
        // Given
        User user = UserGenerator.testAdmin();

        // When
        User result = context.testDefaultParams(user);

        // Then
        assertEquals(result, user);

    }

    @Test
    public void testAdminAction_Failure() {
        // Given
        User user = UserGenerator.testUser();

        // When/Then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> context.testDefaultParams(user));

        assertEquals("The user is not an admin", thrown.getMessage());
    }

    @Test
    public void testAdminAction_MultipleParameters_Success() {
        User user1 = UserGenerator.testUser();
        User user2 = UserGenerator.testAdmin();

        User user = context.testMultipleParams(user1, user2);

        assertEquals(user2, user);
    }

    @Test
    public void testAdminAction_MultipleParameters_Failure() {
        User user1 = UserGenerator.testAdmin();
        User user2 = UserGenerator.testUser();

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> context.testMultipleParams(user1, user2));

        assertEquals("The user within the second parameter is not an admin", thrown.getMessage());
    }

    @Test
    public void testAdminAction_WrongMethodParameterType() {
        // Given
        String user = "User";

        // When/Then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> context.testWrongParameterType(user));

        assertEquals("The user with argument user for type User is not found", thrown.getMessage());
    }

    @Test
    public void testAdminAction_WrongMethodParameterName() {
        // Given
        User user = UserGenerator.testUser();

        // When/Then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> context.testWrongParameterName(user));

        assertEquals("The user with argument user1 for type User is not found", thrown.getMessage());
    }
}