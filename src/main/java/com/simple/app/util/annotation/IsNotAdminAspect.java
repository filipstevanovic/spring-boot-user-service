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
public class IsNotAdminAspect {

    private final UserRepository userRepository;

    @Around("@annotation(isNotAdmin)")
    public Object isNotAdminHandler(ProceedingJoinPoint joinPoint, IsNotAdmin isNotAdmin) throws Throwable {
        var parser = new SpelExpressionParser();
        var context = new StandardEvaluationContext();
        var expression = isNotAdmin.value();

        context.setRootObject(joinPoint.getTarget());
        context.setVariable("userId", joinPoint.getArgs()[0]);

        var resolvedUserId = parser.parseExpression(expression).getValue(context, Long.class);
        var user = userRepository.findById(Objects.requireNonNull(resolvedUserId))
                .orElseThrow(() -> new RuntimeException("User not found under given ID (" + resolvedUserId + ")."));

        if (user.getRole().equals("admin")) {
            String message = "The user is an administrator, so cannot provide a detailed info.";
            log.error(message);
            throw new RuntimeException(message);
        }

        return joinPoint.proceed();
    }
}
