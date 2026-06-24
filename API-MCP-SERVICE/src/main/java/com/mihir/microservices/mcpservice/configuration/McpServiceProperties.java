package com.mihir.microservices.mcpservice.configuration;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for external service URLs and client credentials.
 * Bound from application.properties with prefix "mcp.service".
 */
@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "mcp.service")
public class McpServiceProperties {

    /**
     * Base URL of the Auth Service (e.g., http://localhost:8081).
     */
    private String authServiceUrl;

    /**
     * Base URL of the KYC Service (e.g., http://localhost:8082).
     */
    private String kycServiceUrl;

    /**
     * Client key for authenticating with the Auth Service.
     */
    private String clientKey;

    /**
     * Client secret for authenticating with the Auth Service.
     */
    private String clientSecret;

    /**
     * Base URL of the Fund Service (e.g., https://apimf.icicipruamc.com).
     */
    private String fundServiceUrl;

    /**
     * Base URL of the Branch Search Service (e.g., https://appdr.icicipruamc.com).
     */
    private String branchSearchUrl;

    /**
     * Connection timeout in milliseconds for HTTP calls.
     */
    private int connectionTimeout = 5000;

    /**
     * Read timeout in milliseconds for HTTP calls.
     */
    private int readTimeout = 10000;

}
