package com.mihir.microservices.mcpservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * MCP Service Application - Model Context Protocol Server
 * Exposes Auth and KYC tools via MCP protocol for AI assistants.
 */
@SpringBootApplication
@EnableFeignClients(basePackages = "com.mihir.microservices.mcpservice.integration")
public class McpServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(McpServiceApplication.class, args);
    }

}
