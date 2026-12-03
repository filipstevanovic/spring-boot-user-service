package com.fstevanovic.userservice.exception;

import lombok.Getter;

@Getter
public enum ExceptionEnum {
    BAD_REQUEST(12400, "Bad request"),
    FORBIDDEN(12403, "Forbidden"),
    NOT_FOUND(12404, "Not found"),
    CONFLICT(12409, "Conflict"),
    GENERIC_ERROR(12500, "Generic exception");

    private final int code;
    private final String message;

    ExceptionEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
