package com.fstevanovic.userservice.util.annotation;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * What {@code @IsAdmin} does when the method has no {@code User} parameter, which is the case for
 * the service methods behind the REST endpoints: it checks the authenticated caller.
 */
@SpringBootTest
class IsAdminSecurityContextTest {

    @Autowired
    private IsAdminTestContext context;

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    private static void authenticateAs(String authority) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("someone", "n/a", AuthorityUtils.createAuthorityList(authority)));
    }

    @Test
    void adminCallerIsAllowed() {
        authenticateAs("ROLE_ADMIN");

        assertEquals("done", context.testNoUserParameter());
    }

    @Test
    void nonAdminCallerGetsAccessDenied() {
        authenticateAs("ROLE_USER");

        AccessDeniedException thrown = assertThrows(AccessDeniedException.class, () -> context.testNoUserParameter());

        assertEquals("The user is not an admin", thrown.getMessage());
    }

    @Test
    void callerWithoutAuthenticationIsRejected() {
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> context.testNoUserParameter());

        assertEquals("The user with argument user for type User is not found", thrown.getMessage());
    }

    @Test
    void anonymousCallerIsRejectedLikeNoAuthentication() {
        SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken(
                "key", "anonymous", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));

        assertThrows(IllegalStateException.class, () -> context.testNoUserParameter());
    }
}
