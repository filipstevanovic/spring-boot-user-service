package com.simple.app.util.annotation;

import com.simple.app.entity.User;
import com.simple.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Aspect
@Component
@RequiredArgsConstructor
public class IsAdminAspect {

    private static final ExpressionParser parser = new SpelExpressionParser();
    private static final Logger logger = LoggerFactory.getLogger(IsAdminAspect.class);
    private final UserRepository userRepository;

    @Around("@annotation(isAdmin)")
    public Object adminHandler(ProceedingJoinPoint joinPoint, IsAdmin isAdmin) throws Throwable {
        StandardEvaluationContext context = new StandardEvaluationContext();
        context.setRootObject(joinPoint.getTarget());
        context.setVariable("userId", joinPoint.getArgs()[0]);

        String expression = isAdmin.value();
        Long resolvedUserId = parser.parseExpression(expression).getValue(context, Long.class);
        User user = userRepository.findById(Objects.requireNonNull(resolvedUserId)).orElseThrow();

        if (!user.getRole().equals("admin")) {
            String message = "The user with given ID (" + resolvedUserId + ") is not an administrator.";
            logger.error(message);
            throw new RuntimeException(message);
        }

        return joinPoint.proceed();
    }
}
