package com.mihir.microservices.mcpservice.exception;

/**
 * Exception thrown when authentication operations fail.
 */
public class AuthServiceException extends RuntimeException {

    public AuthServiceException(String message) {
        super(message);
    }

    public AuthServiceException(String message, Throwable cause) {
        super(message, cause);
    }

}
