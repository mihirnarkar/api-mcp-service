package com.mihir.microservices.mcpservice.configuration;

import com.mihir.microservices.mcpservice.service.McpToolService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MCP Server configuration.
 * Registers the MCP tool methods so they are discoverable by MCP clients.
 */
@Configuration
public class McpServerConfig {

    /**
     * Registers all @Tool-annotated methods in McpToolService
     * as MCP-callable tools.
     */
    @Bean
    public ToolCallbackProvider mcpToolCallbackProvider(McpToolService mcpToolService) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(mcpToolService)
                .build();
    }

}
