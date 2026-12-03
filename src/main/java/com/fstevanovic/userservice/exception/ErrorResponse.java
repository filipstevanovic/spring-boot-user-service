package com.fstevanovic.userservice.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/** Body of every error response. {@code details} is only present for validation errors. */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErrorResponse(int code, String message, List<String> details) {
}
