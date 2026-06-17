package com.mihir.microservices.mcpservice.integration;

import com.mihir.microservices.mcpservice.configuration.FeignClientConfig;
import com.mihir.microservices.mcpservice.dto.CheckKycRequest;
import com.mihir.microservices.mcpservice.dto.CheckKycResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * Feign Client for the KYC Service.
 * Calls the KYC Service to check KYC details for a given PAN number.
 */
@FeignClient(
        name = "kycServiceClient",
        url = "${mcp.service.kyc-service-url}",
        configuration = FeignClientConfig.class
)
public interface KycServiceClient {

    /**
     * Checks KYC details for a given PAN number.
     *
     * @param authorization the Bearer token (format: "Bearer {token}")
     * @param clientKey     the client key header
     * @param clientSecret  the client secret header
     * @param request       the KYC check request containing the PAN number
     * @return CheckKycResponse with KYC details
     */
    @PostMapping("/api/v1/kyc/check-kyc")
    CheckKycResponse checkKyc(
            @RequestHeader("Authorization") String authorization,
            @RequestHeader("X-Client-Key") String clientKey,
            @RequestHeader("X-Client-Secret") String clientSecret,
            @RequestBody CheckKycRequest request
    );

}
