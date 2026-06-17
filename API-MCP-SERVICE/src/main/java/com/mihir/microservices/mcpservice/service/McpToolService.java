package com.mihir.microservices.mcpservice.service;

import com.mihir.microservices.mcpservice.configuration.McpServiceProperties;
import com.mihir.microservices.mcpservice.constant.McpConstants;
import com.mihir.microservices.mcpservice.dto.CheckKycRequest;
import com.mihir.microservices.mcpservice.dto.CheckKycResponse;
import com.mihir.microservices.mcpservice.dto.GenerateTokenRequest;
import com.mihir.microservices.mcpservice.dto.GenerateTokenResponse;
import com.mihir.microservices.mcpservice.integration.AuthServiceClient;
import com.mihir.microservices.mcpservice.integration.KycServiceClient;
import com.mihir.microservices.mcpservice.utility.ValidationUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * MCP Tool Service - Exposes banking operations as MCP-callable tools.
 * <p>
 * This service contains methods annotated with @Tool that are automatically
 * discovered and registered by the Spring AI MCP Server framework.
 * AI assistants (VS Code Copilot, Claude Desktop, etc.) can invoke these tools.
 * <p>
 * Uses Feign Clients to communicate with Auth Service and KYC Service.
 */
@Slf4j
@Service
public class McpToolService {

    @Autowired
    private AuthServiceClient authServiceClient;

    @Autowired
    private KycServiceClient kycServiceClient;

    @Autowired
    private McpServiceProperties properties;

    /**
     * MCP Tool: Generate Authentication Token
     * <p>
     * Generates a Bearer access token by calling the Auth Service via Feign.
     * The token is required for authenticated operations like KYC checks.
     *
     * @return A formatted string containing the access token and metadata
     */
    @Tool(description = McpConstants.TOOL_GENERATE_TOKEN_DESC)
    public String generateAuthToken() {
        log.info("MCP Tool invoked: generateAuthToken");

        try {
            GenerateTokenRequest request = GenerateTokenRequest.builder()
                    .clientKey(properties.getClientKey())
                    .clientSecret(properties.getClientSecret())
                    .build();

            GenerateTokenResponse response = authServiceClient.generateToken(request);

            if (!response.isSuccess()) {
                log.error("Token generation was not successful: {}", response.getMessage());
                return "❌ Token generation failed: " + response.getMessage();
            }

            String result = String.format(
                    "✅ Token Generated Successfully!\n\n" +
                    "Access Token: %s\n" +
                    "Token Type: %s\n" +
                    "Expires In: %d seconds\n" +
                    "Message: %s",
                    response.getAccessToken(),
                    response.getTokenType(),
                    response.getExpiresIn(),
                    response.getMessage()
            );

            log.info("generateAuthToken tool completed successfully");
            return result;

        } catch (Exception ex) {
            log.error("generateAuthToken tool failed: {}", ex.getMessage(), ex);
            return "❌ Failed to generate auth token: " + ex.getMessage();
        }
    }

    /**
     * MCP Tool: Check KYC Details
     * <p>
     * Checks KYC (Know Your Customer) details for a given PAN number.
     * This tool automatically:
     * 1. Generates an auth token from the Auth Service (via Feign)
     * 2. Uses the token to query the KYC Service (via Feign)
     * 3. Returns the complete KYC information
     *
     * @param panNumber The Indian PAN number to check (format: ABCDE1234F)
     * @return A formatted string containing the KYC details
     */
    @Tool(description = McpConstants.TOOL_CHECK_KYC_DESC)
    public String checkKyc(
            @ToolParam(description = "The Indian PAN number to check KYC for. Must be in format: 5 uppercase letters + 4 digits + 1 uppercase letter (e.g., BBBPK1234Z)")
            String panNumber) {
        log.info("MCP Tool invoked: checkKyc with PAN: {}", panNumber);

        try {
            // Step 1: Validate PAN number
            String sanitizedPan = ValidationUtil.sanitizePanNumber(panNumber);
            ValidationUtil.validatePanNumber(sanitizedPan);
            log.info("PAN number validated: {}", sanitizedPan);

            // Step 2: Generate auth token via Feign
            log.info("Step 1/2: Generating auth token...");
            GenerateTokenRequest tokenRequest = GenerateTokenRequest.builder()
                    .clientKey(properties.getClientKey())
                    .clientSecret(properties.getClientSecret())
                    .build();

            GenerateTokenResponse tokenResponse = authServiceClient.generateToken(tokenRequest);

            if (!tokenResponse.isSuccess()) {
                log.error("Token generation was not successful: {}", tokenResponse.getMessage());
                return "❌ Authentication failed: " + tokenResponse.getMessage();
            }

            String accessToken = tokenResponse.getAccessToken();
            log.info("Auth token generated successfully");

            // Step 3: Check KYC with the token via Feign
            log.info("Step 2/2: Checking KYC for PAN: {}", sanitizedPan);
            CheckKycRequest kycRequest = CheckKycRequest.builder()
                    .panNumber(sanitizedPan)
                    .build();

            CheckKycResponse kycResponse = kycServiceClient.checkKyc(
                    McpConstants.BEARER_PREFIX + accessToken,
                    properties.getClientKey(),
                    properties.getClientSecret(),
                    kycRequest
            );

            if (!kycResponse.isSuccess()) {
                log.error("KYC check was not successful: {}", kycResponse.getMessage());
                return "❌ KYC check failed: " + kycResponse.getMessage();
            }

            log.info("KYC data retrieved successfully");

            String result = String.format(
                    "✅ KYC Details Retrieved Successfully!\n\n" +
                    "PAN Number: %s\n" +
                    "Full Name: %s\n" +
                    "Email: %s\n" +
                    "Phone Number: %s\n" +
                    "KYC Status: %s\n" +
                    "Token Type: %s\n" +
                    "Message: %s",
                    kycResponse.getPanNumber(),
                    kycResponse.getFullName(),
                    kycResponse.getEmail(),
                    kycResponse.getPhoneNumber(),
                    kycResponse.getKycStatus(),
                    kycResponse.getTokenType(),
                    kycResponse.getMessage()
            );

            log.info("checkKyc tool completed successfully for PAN: {}", sanitizedPan);
            return result;

        } catch (IllegalArgumentException ex) {
            log.error("PAN validation failed: {}", ex.getMessage());
            return "❌ Validation Error: " + ex.getMessage();
        } catch (Exception ex) {
            log.error("checkKyc tool failed: {}", ex.getMessage(), ex);
            return "❌ Failed to check KYC: " + ex.getMessage();
        }
    }

}
