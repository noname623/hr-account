package com.company.hraccount.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class CustomValidationException extends ResponseStatusException {
    public CustomValidationException(String message) {
        this(HttpStatus.BAD_REQUEST, message);
    }

    public CustomValidationException(HttpStatus status, String message) {
        super(status, message);
    }
}
