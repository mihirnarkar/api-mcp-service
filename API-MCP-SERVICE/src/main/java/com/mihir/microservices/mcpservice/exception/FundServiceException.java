package com.mihir.microservices.mcpservice.exception;

/**
 * Exception thrown when fund or branch search operations fail.
 */
public class FundServiceException extends RuntimeException {

    public FundServiceException(String message) {
        super(message);
    }

    public FundServiceException(String message, Throwable cause) {
        super(message, cause);
    }

}
