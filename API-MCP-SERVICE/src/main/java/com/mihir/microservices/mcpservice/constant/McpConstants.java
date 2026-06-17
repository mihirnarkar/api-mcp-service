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

    // ─── Header Names ────────────────────────────────────────────────────
    public static final String HEADER_CONTENT_TYPE = "Content-Type";
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String HEADER_X_CLIENT_KEY = "X-Client-Key";
    public static final String HEADER_X_CLIENT_SECRET = "X-Client-Secret";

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

    // ─── Error Messages ──────────────────────────────────────────────────
    public static final String ERROR_TOKEN_GENERATION_FAILED = "Failed to generate authentication token";
    public static final String ERROR_KYC_CHECK_FAILED = "Failed to check KYC details";
    public static final String ERROR_INVALID_PAN_FORMAT = "Invalid PAN number format. Expected format: ABCDE1234F";
    public static final String ERROR_AUTH_SERVICE_UNREACHABLE = "Auth Service is not reachable";
    public static final String ERROR_KYC_SERVICE_UNREACHABLE = "KYC Service is not reachable";

    // ─── PAN Validation ──────────────────────────────────────────────────
    public static final String PAN_REGEX = "^[A-Z]{5}[0-9]{4}[A-Z]$";

}
