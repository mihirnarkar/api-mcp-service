package com.mihir.microservices.mcpservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for checking KYC details.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckKycRequest {

    @JsonProperty("panNumber")
    private String panNumber;

}
