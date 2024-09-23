package com.simple.app.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@SuppressWarnings("unchecked")
public class ExceptionHandler {

    public static <R> ResponseEntity<R> getException(Exception e) {
        ExceptionEnum exceptionEnum;
        HttpStatus status;

        if (e instanceof ApplicationException appException) {
            exceptionEnum = appException.getExceptionEnum();
            status = determineHttpStatus(exceptionEnum);
            return buildResponse(status, appException);
        } else {
            exceptionEnum = ExceptionEnum.GENERIC_ERROR;
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            return buildResponse(status, new ApplicationException(exceptionEnum));
        }
    }

    private static HttpStatus determineHttpStatus(ExceptionEnum exceptionEnum) {
        return switch (exceptionEnum) {
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case BAD_REQUEST -> HttpStatus.BAD_REQUEST;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }

    private static <R> ResponseEntity<R> buildResponse(HttpStatus status, ApplicationException appException) {
        ResponseBody responseBody = new ResponseBody(appException.getExceptionEnum().getCode(), appException.getMessage());
        return ResponseEntity.status(status).body((R) responseBody);
    }

    private record ResponseBody(int code, String message) {
    }
}