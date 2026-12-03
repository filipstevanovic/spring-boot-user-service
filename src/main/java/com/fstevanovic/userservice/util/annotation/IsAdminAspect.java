package com.fstevanovic.userservice.util.annotation;

import com.fstevanovic.userservice.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Enforces {@link IsAdmin}. Who is checked:
 * <ol>
 *   <li>a method parameter of type {@link User} whose name is {@code userExpression}, if there is
 *       one (its {@code role} must be {@code admin});</li>
 *   <li>otherwise the authenticated caller from the Spring Security context (it needs the
 *       {@code ROLE_ADMIN} authority). This is the case for the service methods behind the
 *       REST endpoints, which have no {@code User} parameter.</li>
 * </ol>
 * A caller that is not an admin gets an {@link AccessDeniedException}, which the REST layer
 * turns into a 403.
 */
@Slf4j
@Aspect
@Component
public class IsAdminAspect {

    private static final String ADMIN_ROLE = "admin";
    private static final String ADMIN_AUTHORITY = "ROLE_ADMIN";

    @Around("@annotation(isAdmin)")
    public Object isAdminHandler(ProceedingJoinPoint joinPoint, IsAdmin isAdmin) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] parameterNames = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();

        User user = null;
        for (int i = 0; i < parameterNames.length; i++) {
            if (isAdmin.userExpression().equals(parameterNames[i]) && args[i] instanceof User) {
                user = (User) args[i];
                break;
            }
        }

        boolean admin;
        if (user != null) {
            admin = ADMIN_ROLE.equals(user.getRole());
        } else {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()
                    || authentication instanceof AnonymousAuthenticationToken) {
                String message = "The user with argument " + isAdmin.userExpression() + " for type User is not found";
                log.error(message);
                throw new IllegalStateException(message);
            }
            admin = authentication.getAuthorities().stream()
                    .anyMatch(authority -> ADMIN_AUTHORITY.equals(authority.getAuthority()));
        }

        if (!admin) {
            String message = isAdmin.errorMessage();
            log.error(message);
            throw new AccessDeniedException(message);
        }

        return joinPoint.proceed();
    }
}
