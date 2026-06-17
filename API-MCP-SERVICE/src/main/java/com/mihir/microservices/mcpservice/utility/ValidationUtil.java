package com.mihir.microservices.mcpservice.utility;

import com.mihir.microservices.mcpservice.constant.McpConstants;
import lombok.extern.slf4j.Slf4j;

import java.util.regex.Pattern;

/**
 * Utility class for validation operations.
 */
@Slf4j
public final class ValidationUtil {

    private static final Pattern PAN_PATTERN = Pattern.compile(McpConstants.PAN_REGEX);

    private ValidationUtil() {
        // Prevent instantiation
    }

    /**
     * Validates that the given PAN number matches the Indian PAN format.
     *
     * @param panNumber the PAN number to validate
     * @return true if the PAN number is valid
     * @throws IllegalArgumentException if the PAN number is null, blank, or invalid format
     */
    public static boolean validatePanNumber(String panNumber) {
        if (panNumber == null || panNumber.isBlank()) {
            log.error("PAN number is null or blank");
            throw new IllegalArgumentException("PAN number cannot be null or empty");
        }

        String trimmedPan = panNumber.trim().toUpperCase();
        if (!PAN_PATTERN.matcher(trimmedPan).matches()) {
            log.error("Invalid PAN number format: {}", panNumber);
            throw new IllegalArgumentException(McpConstants.ERROR_INVALID_PAN_FORMAT + ". Received: " + panNumber);
        }

        log.debug("PAN number validated successfully: {}", trimmedPan);
        return true;
    }

    /**
     * Sanitizes a PAN number by trimming whitespace and converting to uppercase.
     *
     * @param panNumber the PAN number to sanitize
     * @return the sanitized PAN number
     */
    public static String sanitizePanNumber(String panNumber) {
        if (panNumber == null) {
            return null;
        }
        return panNumber.trim().toUpperCase();
    }

}
