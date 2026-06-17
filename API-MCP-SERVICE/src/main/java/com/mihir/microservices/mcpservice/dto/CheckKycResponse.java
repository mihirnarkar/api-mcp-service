package com.mihir.microservices.mcpservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO from the KYC Service's check-kyc endpoint.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckKycResponse {

    @JsonProperty("success")
    private boolean success;

    @JsonProperty("message")
    private String message;

    @JsonProperty("panNumber")
    private String panNumber;

    @JsonProperty("fullName")
    private String fullName;

    @JsonProperty("email")
    private String email;

    @JsonProperty("phoneNumber")
    private String phoneNumber;

    @JsonProperty("kycStatus")
    private String kycStatus;

    @JsonProperty("tokenType")
    private String tokenType;

}
