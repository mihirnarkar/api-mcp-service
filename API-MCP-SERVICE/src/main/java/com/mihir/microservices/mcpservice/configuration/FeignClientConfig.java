package com.mihir.microservices.mcpservice.configuration;

import feign.Logger;
import feign.Request;
import feign.codec.ErrorDecoder;
import com.mihir.microservices.mcpservice.exception.AuthServiceException;
import com.mihir.microservices.mcpservice.exception.FundServiceException;
import com.mihir.microservices.mcpservice.exception.KycServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Feign Client configuration.
 * Configures timeouts, logging level, and error decoding for all Feign clients.
 */
@Slf4j
@Configuration
public class FeignClientConfig {

    /**
     * Feign request options: connection timeout and read timeout.
     */
    @Bean
    public Request.Options feignRequestOptions() {
        return new Request.Options(
                5000, TimeUnit.MILLISECONDS,   // connection timeout
                10000, TimeUnit.MILLISECONDS,  // read timeout
                true                            // follow redirects
        );
    }

    /**
     * Feign logger level - FULL for debugging, BASIC for production.
     */
    @Bean
    public Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL;
    }

    /**
     * Custom error decoder to convert Feign errors into domain-specific exceptions.
     */
    @Bean
    public ErrorDecoder feignErrorDecoder() {
        return (methodKey, response) -> {
            String requestUrl = response.request().url();
            int status = response.status();
            String reason = response.reason() != null ? response.reason() : "Unknown error";

            log.error("Feign call failed - Method: {}, URL: {}, Status: {}, Reason: {}",
                    methodKey, requestUrl, status, reason);

            String errorBody;
            try {
                errorBody = response.body() != null
                        ? new String(response.body().asInputStream().readAllBytes())
                        : reason;
            } catch (Exception e) {
                errorBody = reason;
            }

            // Route to the correct exception type based on the target service
            if (requestUrl.contains("/api/v1/auth/")) {
                return new AuthServiceException(
                        String.format("Auth Service error [HTTP %d]: %s", status, errorBody));
            } else if (requestUrl.contains("/api/v1/kyc/")) {
                return new KycServiceException(
                        String.format("KYC Service error [HTTP %d]: %s", status, errorBody));
            } else if (requestUrl.contains("/fs/v1/funds/")) {
                return new FundServiceException(
                        String.format("Fund Service error [HTTP %d]: %s", status, errorBody));
            } else if (requestUrl.contains("/api/bff/v1/search/")) {
                return new FundServiceException(
                        String.format("Branch Search Service error [HTTP %d]: %s", status, errorBody));
            }

            return new RuntimeException(
                    String.format("External service error [HTTP %d]: %s", status, errorBody));
        };
    }

}
