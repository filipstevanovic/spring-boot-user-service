package com.fstevanovic.userservice.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;

/**
 * One place that turns exceptions into the {@code {code, message}} error body. Extends
 * {@link ResponseEntityExceptionHandler} so Spring MVC's own errors (405, 415, unknown path...)
 * keep their proper status instead of falling into the catch-all below and becoming a 500.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ErrorResponse> handleApplication(ApplicationException e) {
        ExceptionEnum type = e.getExceptionEnum();
        return body(statusOf(type), type, e.getMessage(), null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException e) {
        return body(HttpStatus.FORBIDDEN, ExceptionEnum.FORBIDDEN, e.getMessage(), null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception e) {
        log.error("Unexpected error", e);
        return body(HttpStatus.INTERNAL_SERVER_ERROR, ExceptionEnum.GENERIC_ERROR,
                ExceptionEnum.GENERIC_ERROR.getMessage(), null);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers, HttpStatusCode status,
                                                                  WebRequest request) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .sorted()
                .toList();
        return objectBody(HttpStatus.BAD_REQUEST, ExceptionEnum.BAD_REQUEST, "Validation failed", details);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                  HttpHeaders headers, HttpStatusCode status,
                                                                  WebRequest request) {
        return objectBody(HttpStatus.BAD_REQUEST, ExceptionEnum.BAD_REQUEST, "Malformed request body", null);
    }

    private static HttpStatus statusOf(ExceptionEnum type) {
        return switch (type) {
            case BAD_REQUEST -> HttpStatus.BAD_REQUEST;
            case FORBIDDEN -> HttpStatus.FORBIDDEN;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
            case GENERIC_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }

    private static ResponseEntity<ErrorResponse> body(HttpStatus status, ExceptionEnum type, String message,
                                                      List<String> details) {
        return ResponseEntity.status(status).body(new ErrorResponse(type.getCode(), message, details));
    }

    private static ResponseEntity<Object> objectBody(HttpStatus status, ExceptionEnum type, String message,
                                                     List<String> details) {
        return ResponseEntity.status(status).body(new ErrorResponse(type.getCode(), message, details));
    }
}
