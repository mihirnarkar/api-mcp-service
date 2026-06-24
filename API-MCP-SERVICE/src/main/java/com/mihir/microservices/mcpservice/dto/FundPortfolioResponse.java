package com.mihir.microservices.mcpservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO from the Fund Portfolio API.
 * Maps the response from /fs/v1/funds/{fundId}/portfolio?type={type}
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FundPortfolioResponse {

    @JsonProperty("success")
    private Success success;

    /**
     * Success wrapper containing the portfolio data.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Success {

        @JsonProperty("data")
        private List<PortfolioItem> data;

        @JsonProperty("successCode")
        private String successCode;

        @JsonProperty("responseMessage")
        private String responseMessage;
    }

    /**
     * Individual portfolio item with sector name and allocation percentage.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PortfolioItem {

        @JsonProperty("name")
        private String name;

        @JsonProperty("value")
        private String value;
    }

}
