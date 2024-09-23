package com.simple.app.util.annotation;

import com.simple.app.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class IsAdminAspect {

    @Around("@annotation(isAdmin)")
    public Object isAdminHandler(ProceedingJoinPoint joinPoint, IsAdmin isAdmin) throws Throwable {
        // Get method signature and parameter names
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] parameterNames = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();

        // Find the User parameter by name
        User user = null;
        for (int i = 0; i < parameterNames.length; i++) {
            if (isAdmin.userExpression().equals(parameterNames[i]) && args[i] instanceof User) {
                user = (User) args[i];
                break;
            }
        }

        if (user == null) {
            String message = "The user with argument " + isAdmin.userExpression() + " for type User is not found";
            log.error(message);
            throw new RuntimeException(message);
        }

        // Check if the user is an admin
        if (!user.getRole().equals("admin")) {
            String message = isAdmin.errorMessage();
            log.error(message);
            throw new RuntimeException(message);
        }

        // Proceed to the original method
        return joinPoint.proceed();
    }
}