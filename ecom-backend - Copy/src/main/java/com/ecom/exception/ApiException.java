package com.ecom.exception;

import org.springframework.http.HttpStatus;

/** Business rule todne par ye throw karo, GlobalExceptionHandler JSON error bana dega. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
