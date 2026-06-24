package com.mihir.microservices.mcpservice.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Health check controller for the MCP Service.
 * Provides basic health and info endpoints for monitoring.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/mcp")
public class McpController {

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        log.debug("Health check requested");
        Map<String, Object> healthResponse = new LinkedHashMap<>();
        healthResponse.put("status", "UP");
        healthResponse.put("service", "API-MCP-SERVICE");
        healthResponse.put("timestamp", LocalDateTime.now().toString());
        healthResponse.put("description", "MCP Server for Banking KYC and Auth tools");
        return ResponseEntity.status(HttpStatus.OK).body(healthResponse);
    }

    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> info() {
        log.debug("Info requested");
        Map<String, Object> infoResponse = new LinkedHashMap<>();
        infoResponse.put("service", "API-MCP-SERVICE");
        infoResponse.put("version", "1.0.0");
        infoResponse.put("protocol", "MCP (Model Context Protocol)");
        infoResponse.put("transport", "HTTP/SSE (WebMVC)");
        infoResponse.put("tools", new String[]{"generateAuthToken", "checkKyc", "getFundQuantMetrics", "getFundPortfolio", "searchBranch"});
        infoResponse.put("description", "MCP Server exposing Auth, KYC, Fund Metrics, Fund Portfolio, and Branch Search tools for AI assistants");
        return ResponseEntity.status(HttpStatus.OK).body(infoResponse);
    }

}
