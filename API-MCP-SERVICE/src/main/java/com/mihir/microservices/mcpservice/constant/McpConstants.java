package com.mihir.microservices.mcpservice.constant;

/**
 * Constants used across the MCP Service.
 */
public final class McpConstants {

    private McpConstants() {
        // Prevent instantiation
    }

    // ─── API Endpoints ───────────────────────────────────────────────────
    public static final String AUTH_GENERATE_TOKEN_PATH = "/api/v1/auth/generate-token";
    public static final String KYC_CHECK_KYC_PATH = "/api/v1/kyc/check-kyc";
    public static final String FUND_QUANT_METRICS_PATH = "/fs/v1/funds/{fundId}/quants";
    public static final String FUND_PORTFOLIO_PATH = "/fs/v1/funds/{fundId}/portfolio";
    public static final String BRANCH_SEARCH_PATH = "/api/bff/v1/search/smart_search/query";

    // ─── Header Names ────────────────────────────────────────────────────
    public static final String HEADER_CONTENT_TYPE = "Content-Type";
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String HEADER_X_CLIENT_KEY = "X-Client-Key";
    public static final String HEADER_X_CLIENT_SECRET = "X-Client-Secret";
    public static final String HEADER_ENV = "env";

    // ─── Header Values ───────────────────────────────────────────────────
    public static final String ENV_API = "api";

    // ─── Token Constants ─────────────────────────────────────────────────
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String CONTENT_TYPE_JSON = "application/json";

    // ─── Tool Descriptions ───────────────────────────────────────────────
    public static final String TOOL_GENERATE_TOKEN_DESC =
            "Generates an authentication access token by calling the Auth Service. " +
            "This token is required to access other secured APIs like KYC. " +
            "Returns the access token, token type, and expiry information.";

    public static final String TOOL_CHECK_KYC_DESC =
            "Checks KYC (Know Your Customer) details for a given PAN number. " +
            "This tool automatically generates an auth token first, then uses it to query the KYC service. " +
            "Returns the full KYC information including name, email, phone, and KYC status. " +
            "The PAN number must be in the format: 5 uppercase letters, 4 digits, 1 uppercase letter (e.g., BBBPK1234Z).";

    public static final String TOOL_GET_FUND_QUANT_METRICS_DESC =
            "Fetches quantitative metrics for a mutual fund by its fund ID. " +
            "Returns equity metrics such as Average PE, Sharpe Ratio, Standard Deviation, Portfolio Beta, " +
            "Average PBV, Average Dividend Yield, Net Equity, R-Squared, and Capital Turnover Ratio. " +
            "Also returns debt metrics such as Average Maturity, Modified Duration, Macaulay Duration, and YTM. " +
            "The fund ID is a numeric identifier (e.g., 3443).";

    public static final String TOOL_GET_FUND_PORTFOLIO_DESC =
            "Fetches the sector-wise portfolio allocation for a mutual fund by its fund ID. " +
            "Returns a list of sectors with their allocation percentages (e.g., Automobile 23.95%, Financial Services 20.10%). " +
            "The fund ID is a numeric identifier (e.g., 3443). " +
            "The type parameter specifies the portfolio view type (e.g., 'ST' for sector-wise).";

    public static final String TOOL_SEARCH_BRANCH_DESC =
            "Searches for ICICI Prudential AMC branch locations and related documents using a smart search query. " +
            "Returns branch details including address, Google Maps link, and related documents such as notices and addendums. " +
            "The search query can be a city name, area name, or any relevant keyword (e.g., 'andheri', 'mumbai', 'kalyan').";

    // ─── Error Messages ──────────────────────────────────────────────────
    public static final String ERROR_TOKEN_GENERATION_FAILED = "Failed to generate authentication token";
    public static final String ERROR_KYC_CHECK_FAILED = "Failed to check KYC details";
    public static final String ERROR_INVALID_PAN_FORMAT = "Invalid PAN number format. Expected format: ABCDE1234F";
    public static final String ERROR_AUTH_SERVICE_UNREACHABLE = "Auth Service is not reachable";
    public static final String ERROR_KYC_SERVICE_UNREACHABLE = "KYC Service is not reachable";
    public static final String ERROR_FUND_QUANT_METRICS_FAILED = "Failed to fetch fund quantitative metrics";
    public static final String ERROR_FUND_PORTFOLIO_FAILED = "Failed to fetch fund portfolio";
    public static final String ERROR_BRANCH_SEARCH_FAILED = "Failed to search branch";
    public static final String ERROR_FUND_SERVICE_UNREACHABLE = "Fund Service is not reachable";
    public static final String ERROR_BRANCH_SEARCH_SERVICE_UNREACHABLE = "Branch Search Service is not reachable";

    // ─── PAN Validation ──────────────────────────────────────────────────
    public static final String PAN_REGEX = "^[A-Z]{5}[0-9]{4}[A-Z]$";

}
