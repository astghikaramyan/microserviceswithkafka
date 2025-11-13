package com.example.resourceprocessor.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

/**
 * @author jabkevich
 */
public class ApiException extends RuntimeException {
    private final HttpStatus errorCode;
    private final Map<String, String> details;


    public ApiException(
            String message,
            Map<String, String> details,
            HttpStatus errorCode) {
        super(message);
        this.errorCode = errorCode;
        this.details = details;
    }
    public ApiException(String message, HttpStatus errorCode) {
        super(message);
        this.errorCode = errorCode;
        this.details = null;
    }

    public HttpStatus getErrorCode() {
        return errorCode;
    }

    public Map<String, String> getDetails() {
        return details;
    }
}
