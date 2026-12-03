package com.fstevanovic.userservice.exception;

import lombok.Getter;

@Getter
public class ApplicationException extends RuntimeException {
    private final ExceptionEnum exceptionEnum;

    public ApplicationException(ExceptionEnum exceptionEnum) {
        super(exceptionEnum.getMessage());
        this.exceptionEnum = exceptionEnum;
    }

    public ApplicationException(ExceptionEnum exceptionEnum, String message) {
        super(message);
        this.exceptionEnum = exceptionEnum;
    }
}
