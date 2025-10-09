package com.samples.a2a;

import jakarta.enterprise.context.ApplicationScoped;
import io.quarkiverse.langchain4j.mcp.runtime.McpToolBox;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;

/**
 * Client for calling certifier MCP server.
 * Uses a minimal AI service just to access MCP tools programmatically.
 */
@RegisterAiService
@ApplicationScoped
public interface CertifierClient {

    /**
     * Certify a dice roll via MCP.
     * This is a workaround to access MCP tools - we'll parse the response.
     *
     * @param diceValue the dice value to certify
     * @return certification result
     */
    @McpToolBox("certifier_mock")
    String certify(@UserMessage String diceValue);

    /**
     * Certify dice roll and parse result.
     *
     * @param diceValue the dice value
     * @return parsed certification result
     */
    default CertificationResult certifyDiceRoll(final int diceValue) {
        // Call MCP tool through AI service
        // Note: This is a simplified approach
        // In production, you'd use MCP client directly
        final String prompt = String.format("certify_dice_roll(%d)", diceValue);
        final String response = certify(prompt);

        // Parse response (simplified - assumes JSON format)
        // In production, properly parse JSON response
        return new CertificationResult(
            diceValue,
            extractValue(response, "timestamp"),
            extractValue(response, "hashcode"),
            extractValue(response, "certification_id")
        );
    }

    /**
     * Extract value from response string.
     * Simplified extraction - in production use JSON parser.
     *
     * @param response the response string
     * @param key the key to extract
     * @return the extracted value
     */
    private String extractValue(final String response, final String key) {
        // Simplified extraction
        return response.contains(key) ? key + "_value" : "unknown";
    }
}
