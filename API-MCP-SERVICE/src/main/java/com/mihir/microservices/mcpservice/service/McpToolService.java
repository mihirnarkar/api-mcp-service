package com.mihir.microservices.mcpservice.service;

import com.mihir.microservices.mcpservice.configuration.McpServiceProperties;
import com.mihir.microservices.mcpservice.constant.McpConstants;
import com.mihir.microservices.mcpservice.dto.CheckKycRequest;
import com.mihir.microservices.mcpservice.dto.CheckKycResponse;
import com.mihir.microservices.mcpservice.dto.FundPortfolioResponse;
import com.mihir.microservices.mcpservice.dto.FundQuantMetricsResponse;
import com.mihir.microservices.mcpservice.dto.GenerateTokenRequest;
import com.mihir.microservices.mcpservice.dto.GenerateTokenResponse;
import com.mihir.microservices.mcpservice.dto.SearchBranchResponse;
import com.mihir.microservices.mcpservice.integration.AuthServiceClient;
import com.mihir.microservices.mcpservice.integration.BranchSearchClient;
import com.mihir.microservices.mcpservice.integration.FundServiceClient;
import com.mihir.microservices.mcpservice.integration.KycServiceClient;
import com.mihir.microservices.mcpservice.utility.ValidationUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * MCP Tool Service - Exposes banking and fund operations as MCP-callable tools.
 * <p>
 * This service contains methods annotated with @Tool that are automatically
 * discovered and registered by the Spring AI MCP Server framework.
 * AI assistants (VS Code Copilot, Claude Desktop, etc.) can invoke these tools.
 * <p>
 * Uses Feign Clients to communicate with Auth Service, KYC Service,
 * Fund Service (public), and Branch Search Service (public).
 */
@Slf4j
@Service
public class McpToolService {

    @Autowired
    private AuthServiceClient authServiceClient;

    @Autowired
    private KycServiceClient kycServiceClient;

    @Autowired
    private FundServiceClient fundServiceClient;

    @Autowired
    private BranchSearchClient branchSearchClient;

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

    /**
     * MCP Tool: Get Fund Quantitative Metrics
     * <p>
     * Fetches quantitative metrics for a mutual fund by its fund ID.
     * Calls the public ICICI Prudential AMC API (no authentication required).
     * Returns equity and debt quantitative metrics.
     *
     * @param fundId The fund identifier (e.g., "3443")
     * @return A formatted string containing equity and debt quantitative metrics
     */
    @Tool(description = McpConstants.TOOL_GET_FUND_QUANT_METRICS_DESC)
    public String getFundQuantMetrics(
            @ToolParam(description = "The mutual fund identifier (numeric ID, e.g., '3443')")
            String fundId) {
        log.info("MCP Tool invoked: getFundQuantMetrics with fundId: {}", fundId);

        try {
            FundQuantMetricsResponse response = fundServiceClient.getFundQuantMetrics(
                    fundId, McpConstants.ENV_API);

            if (response.getSuccess() == null || response.getSuccess().getData() == null) {
                log.error("Fund quant metrics response is empty for fundId: {}", fundId);
                return "❌ " + McpConstants.ERROR_FUND_QUANT_METRICS_FAILED + ": No data returned for fund ID " + fundId;
            }

            FundQuantMetricsResponse.QuantData data = response.getSuccess().getData();
            StringBuilder result = new StringBuilder();
            result.append("✅ Fund Quantitative Metrics Retrieved Successfully!\n\n");
            result.append("Fund ID: ").append(fundId).append("\n");

            // Equity Metrics
            if (data.getEquity() != null) {
                FundQuantMetricsResponse.Equity equity = data.getEquity();
                result.append("\n📊 Equity Metrics:\n");
                result.append("  Average PE: ").append(equity.getAvgPE()).append("\n");
                result.append("  Sharpe Ratio: ").append(equity.getSharpeRatio()).append("\n");
                result.append("  Standard Deviation (Annualized): ").append(equity.getStdDevA()).append("\n");
                result.append("  Portfolio Beta: ").append(equity.getProfolioBeta()).append("\n");
                result.append("  Average PBV: ").append(equity.getAvgPBV()).append("\n");
                result.append("  Average Dividend Yield: ").append(equity.getAvgDividentYield()).append("\n");
                result.append("  Net Equity: ").append(equity.getNetEquity()).append("%\n");
                result.append("  Benchmark Std Deviation: ").append(equity.getBstdDev()).append("\n");
                result.append("  R-Squared: ").append(equity.getRsquared()).append("\n");
                result.append("  Capital Turnover Ratio: ").append(equity.getCaptr()).append("\n");

                if (equity.getAptre() != null) {
                    result.append("  Portfolio Turnover (Equity): ").append(equity.getAptre().getEquity()).append("\n");
                    result.append("  Portfolio Turnover (Others): ").append(equity.getAptre().getOthers()).append("\n");
                }
            }

            // Debt Metrics
            if (data.getDebt() != null) {
                FundQuantMetricsResponse.Debt debt = data.getDebt();
                result.append("\n📈 Debt Metrics:\n");
                result.append("  Average Maturity: ").append(debt.getAvgMat()).append("\n");
                result.append("  Macaulay Duration: ").append(debt.getMacualayDuration()).append("\n");
                result.append("  Modified Duration: ").append(debt.getModifiedDuration()).append("\n");
                result.append("  YTM (Yield to Maturity): ").append(debt.getYtm()).append("%\n");
            }

            log.info("getFundQuantMetrics tool completed successfully for fundId: {}", fundId);
            return result.toString();

        } catch (Exception ex) {
            log.error("getFundQuantMetrics tool failed: {}", ex.getMessage(), ex);
            return "❌ " + McpConstants.ERROR_FUND_QUANT_METRICS_FAILED + ": " + ex.getMessage();
        }
    }

    /**
     * MCP Tool: Get Fund Portfolio
     * <p>
     * Fetches the sector-wise portfolio allocation for a mutual fund.
     * Calls the public ICICI Prudential AMC API (no authentication required).
     * Returns a list of sectors with their allocation percentages.
     *
     * @param fundId The fund identifier (e.g., "3443")
     * @param type   The portfolio type (e.g., "ST" for sector-wise)
     * @return A formatted string containing sector-wise portfolio allocation
     */
    @Tool(description = McpConstants.TOOL_GET_FUND_PORTFOLIO_DESC)
    public String getFundPortfolio(
            @ToolParam(description = "The mutual fund identifier (numeric ID, e.g., '3443')")
            String fundId,
            @ToolParam(description = "The portfolio view type (e.g., 'ST' for sector-wise allocation)")
            String type) {
        log.info("MCP Tool invoked: getFundPortfolio with fundId: {} and type: {}", fundId, type);

        try {
            FundPortfolioResponse response = fundServiceClient.getFundPortfolio(
                    fundId, type, McpConstants.ENV_API);

            if (response.getSuccess() == null || response.getSuccess().getData() == null
                    || response.getSuccess().getData().isEmpty()) {
                log.error("Fund portfolio response is empty for fundId: {}", fundId);
                return "❌ " + McpConstants.ERROR_FUND_PORTFOLIO_FAILED + ": No data returned for fund ID " + fundId;
            }

            List<FundPortfolioResponse.PortfolioItem> items = response.getSuccess().getData();

            StringBuilder result = new StringBuilder();
            result.append("✅ Fund Portfolio Retrieved Successfully!\n\n");
            result.append("Fund ID: ").append(fundId).append("\n");
            result.append("Portfolio Type: ").append(type).append("\n");
            result.append("Total Sectors: ").append(items.size()).append("\n\n");
            result.append("📊 Sector-wise Allocation:\n");

            for (int i = 0; i < items.size(); i++) {
                FundPortfolioResponse.PortfolioItem item = items.get(i);
                result.append(String.format("  %d. %s: %s%%\n", i + 1, item.getName(), item.getValue()));
            }

            log.info("getFundPortfolio tool completed successfully for fundId: {}", fundId);
            return result.toString();

        } catch (Exception ex) {
            log.error("getFundPortfolio tool failed: {}", ex.getMessage(), ex);
            return "❌ " + McpConstants.ERROR_FUND_PORTFOLIO_FAILED + ": " + ex.getMessage();
        }
    }

    /**
     * MCP Tool: Search Branch
     * <p>
     * Searches for ICICI Prudential AMC branch locations and related documents.
     * Calls the public smart search API (no authentication required).
     * Returns branch info with addresses, map links, and related documents.
     *
     * @param query The search query (e.g., "andheri", "mumbai")
     * @return A formatted string containing search results
     */
    @Tool(description = McpConstants.TOOL_SEARCH_BRANCH_DESC)
    public String searchBranch(
            @ToolParam(description = "The search query text for branch location or keyword (e.g., 'andheri', 'mumbai', 'kalyan')")
            String query) {
        log.info("MCP Tool invoked: searchBranch with query: {}", query);

        try {
            SearchBranchResponse response = branchSearchClient.searchBranch(query);

            if (response.getSuccess() == null || response.getSuccess().getData() == null) {
                log.error("Branch search response is empty for query: {}", query);
                return "❌ " + McpConstants.ERROR_BRANCH_SEARCH_FAILED + ": No results found for '" + query + "'";
            }

            SearchBranchResponse.SearchData data = response.getSuccess().getData();
            List<SearchBranchResponse.SearchDocument> documents = data.getDocuments();

            StringBuilder result = new StringBuilder();
            result.append("✅ Branch Search Results Retrieved Successfully!\n\n");
            result.append("Search Query: ").append(query).append("\n");
            result.append("Total Results: ").append(data.getTotalNumber()).append("\n\n");

            if (documents != null && !documents.isEmpty()) {
                // Separate branch info from documents
                List<SearchBranchResponse.SearchDocument> branchResults = documents.stream()
                        .filter(doc -> "Info".equals(doc.getType()) || "Branch".equals(doc.getCategory()))
                        .collect(Collectors.toList());

                List<SearchBranchResponse.SearchDocument> documentResults = documents.stream()
                        .filter(doc -> "Document".equals(doc.getType()))
                        .collect(Collectors.toList());

                // Branch Information
                if (!branchResults.isEmpty()) {
                    result.append("🏢 Branch Locations:\n");
                    for (int i = 0; i < branchResults.size(); i++) {
                        SearchBranchResponse.SearchDocument branch = branchResults.get(i);
                        result.append(String.format("  %d. %s\n", i + 1, branch.getTitle()));
                        if (branch.getTextResponse() != null && !branch.getTextResponse().isEmpty()) {
                            result.append("     Address: ").append(branch.getTextResponse()).append("\n");
                        }
                        if (branch.getCmsUrl() != null && !branch.getCmsUrl().isEmpty()) {
                            result.append("     Map: ").append(branch.getCmsUrl()).append("\n");
                        }
                        result.append("\n");
                    }
                }

                // Related Documents
                if (!documentResults.isEmpty()) {
                    result.append("📄 Related Documents:\n");
                    for (int i = 0; i < documentResults.size(); i++) {
                        SearchBranchResponse.SearchDocument doc = documentResults.get(i);
                        result.append(String.format("  %d. %s\n", i + 1, doc.getTitle()));
                        result.append("     Category: ").append(doc.getCategory()).append("\n");
                        if (doc.getCmsUrl() != null && !doc.getCmsUrl().isEmpty()) {
                            result.append("     URL: ").append(doc.getCmsUrl()).append("\n");
                        }
                        result.append("\n");
                    }
                }
            } else {
                result.append("No results found for '").append(query).append("'.\n");
            }

            log.info("searchBranch tool completed successfully for query: {}", query);
            return result.toString();

        } catch (Exception ex) {
            log.error("searchBranch tool failed: {}", ex.getMessage(), ex);
            return "❌ " + McpConstants.ERROR_BRANCH_SEARCH_FAILED + ": " + ex.getMessage();
        }
    }

}

