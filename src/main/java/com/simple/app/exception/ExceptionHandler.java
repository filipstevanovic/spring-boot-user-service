package com.simple.app.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@SuppressWarnings("unchecked")
public class ExceptionHandler {

    private static final String GENERAL_MESSAGE = "Generic exception";

    public static <R> ResponseEntity<R> getException(Exception e) {
        String message = e.getMessage() != null ? e.getMessage() : GENERAL_MESSAGE;

        return new ResponseEntity<R>((R) new ApplicationError(message), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}