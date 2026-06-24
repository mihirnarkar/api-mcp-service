package com.mihir.microservices.mcpservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO from the Fund Quantitative Metrics API.
 * Maps the response from /fs/v1/funds/{fundId}/quants
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FundQuantMetricsResponse {

    @JsonProperty("success")
    private Success success;

    @JsonProperty("error")
    private Object error;

    /**
     * Success wrapper containing the quantitative data.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Success {

        @JsonProperty("successCode")
        private String successCode;

        @JsonProperty("responseMessage")
        private String responseMessage;

        @JsonProperty("data")
        private QuantData data;
    }

    /**
     * Quantitative data containing equity and debt metrics.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QuantData {

        @JsonProperty("equity")
        private Equity equity;

        @JsonProperty("debt")
        private Debt debt;
    }

    /**
     * Equity quantitative metrics.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Equity {

        @JsonProperty("avgPE")
        private String avgPE;

        @JsonProperty("stdDevA")
        private String stdDevA;

        @JsonProperty("netEquity")
        private String netEquity;

        @JsonProperty("avgDividentYield")
        private String avgDividentYield;

        @JsonProperty("sharpeRatio")
        private String sharpeRatio;

        @JsonProperty("profolioBeta")
        private String profolioBeta;

        @JsonProperty("bstdDev")
        private String bstdDev;

        @JsonProperty("avgPBV")
        private String avgPBV;

        @JsonProperty("captr")
        private String captr;

        @JsonProperty("aptre")
        private Aptre aptre;

        @JsonProperty("rsquared")
        private String rsquared;
    }

    /**
     * Asset Portfolio Turnover Ratio Entry.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Aptre {

        @JsonProperty("others")
        private String others;

        @JsonProperty("equity")
        private String equity;
    }

    /**
     * Debt quantitative metrics.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Debt {

        @JsonProperty("avgMat")
        private String avgMat;

        @JsonProperty("macualayDuration")
        private String macualayDuration;

        @JsonProperty("modifiedDuration")
        private String modifiedDuration;

        @JsonProperty("ytm")
        private String ytm;
    }

}
