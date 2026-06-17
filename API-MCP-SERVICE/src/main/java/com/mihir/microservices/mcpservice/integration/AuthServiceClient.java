package com.mihir.microservices.mcpservice.integration;

import com.mihir.microservices.mcpservice.configuration.FeignClientConfig;
import com.mihir.microservices.mcpservice.dto.GenerateTokenRequest;
import com.mihir.microservices.mcpservice.dto.GenerateTokenResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Feign Client for the Auth Service.
 * Calls the Auth Service to generate access tokens.
 */
@FeignClient(
        name = "authServiceClient",
        url = "${mcp.service.auth-service-url}",
        configuration = FeignClientConfig.class
)
public interface AuthServiceClient {

    /**
     * Generates an access token from the Auth Service.
     *
     * @param request the token generation request containing clientKey and clientSecret
     * @return GenerateTokenResponse with the access token
     */
    @PostMapping("/api/v1/auth/generate-token")
    GenerateTokenResponse generateToken(@RequestBody GenerateTokenRequest request);

}
