package com.smartlibrary.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class UnauthorizedCollegeAccessException extends RuntimeException {
    public UnauthorizedCollegeAccessException(String message) {
        super(message);
    }
}
