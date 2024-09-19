package com.simple.app.util.annotation;

import com.simple.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class IsAdminAspect {

    private final UserRepository userRepository;

    @Around("@annotation(isAdmin)")
    public Object isAdminHandler(ProceedingJoinPoint joinPoint, IsAdmin isAdmin) throws Throwable {
        var parser = new SpelExpressionParser();
        var context = new StandardEvaluationContext();
        var expression = isAdmin.value();

        context.setRootObject(joinPoint.getTarget());
        context.setVariable("userId", joinPoint.getArgs()[0]);

        var resolvedUserId = parser.parseExpression(expression).getValue(context, Long.class);
        var user = userRepository.findById(Objects.requireNonNull(resolvedUserId)).orElseThrow();

        if (!user.getRole().equals("admin")) {
            String message = "The user with given ID (" + resolvedUserId + ") is not an administrator.";
            log.error(message);
            throw new RuntimeException(message);
        }

        return joinPoint.proceed();
    }
}
