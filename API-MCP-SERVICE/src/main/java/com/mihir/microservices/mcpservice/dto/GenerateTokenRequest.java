package com.mihir.microservices.mcpservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for generating an authentication token.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateTokenRequest {

    @JsonProperty("clientKey")
    private String clientKey;

    @JsonProperty("clientSecret")
    private String clientSecret;

}
