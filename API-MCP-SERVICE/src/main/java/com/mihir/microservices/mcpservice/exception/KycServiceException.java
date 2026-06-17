package com.mihir.microservices.mcpservice.exception;

/**
 * Exception thrown when KYC operations fail.
 */
public class KycServiceException extends RuntimeException {

    public KycServiceException(String message) {
        super(message);
    }

    public KycServiceException(String message, Throwable cause) {
        super(message, cause);
    }

}
