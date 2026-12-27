package com.oota.service;

import org.springframework.http.HttpStatus;

/** A rule was broken. The message is written for the user and is shown as it is. */
public class BusinessException extends RuntimeException {
    private final HttpStatus status;

    public BusinessException(String message) { this(HttpStatus.UNPROCESSABLE_ENTITY, message); }

    public BusinessException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public static BusinessException notFound(String what) {
        return new BusinessException(HttpStatus.NOT_FOUND, what + " was not found.");
    }

    public static BusinessException forbidden(String message) {
        return new BusinessException(HttpStatus.FORBIDDEN, message);
    }

    public HttpStatus getStatus() { return status; }
}
