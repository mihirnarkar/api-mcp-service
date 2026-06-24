package com.mihir.microservices.mcpservice.integration;

import com.mihir.microservices.mcpservice.configuration.FeignClientConfig;
import com.mihir.microservices.mcpservice.dto.FundPortfolioResponse;
import com.mihir.microservices.mcpservice.dto.FundQuantMetricsResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Feign Client for the ICICI Prudential AMC Fund Service.
 * Calls public fund APIs for quantitative metrics and portfolio data.
 * No authentication required - these are public APIs.
 */
@FeignClient(
        name = "fundServiceClient",
        url = "${mcp.service.fund-service-url}",
        configuration = FeignClientConfig.class
)
public interface FundServiceClient {

    /**
     * Fetches quantitative metrics for a given fund.
     *
     * @param fundId the fund identifier (e.g., 3443)
     * @param env    the environment header (e.g., "api")
     * @return FundQuantMetricsResponse with equity and debt metrics
     */
    @GetMapping("/fs/v1/funds/{fundId}/quants")
    FundQuantMetricsResponse getFundQuantMetrics(
            @PathVariable("fundId") String fundId,
            @RequestHeader("env") String env
    );

    /**
     * Fetches portfolio allocation for a given fund.
     *
     * @param fundId the fund identifier (e.g., 3443)
     * @param type   the portfolio type (e.g., "ST" for sector-wise)
     * @param env    the environment header (e.g., "api")
     * @return FundPortfolioResponse with sector-wise allocation data
     */
    @GetMapping("/fs/v1/funds/{fundId}/portfolio")
    FundPortfolioResponse getFundPortfolio(
            @PathVariable("fundId") String fundId,
            @RequestParam("type") String type,
            @RequestHeader("env") String env
    );

}
