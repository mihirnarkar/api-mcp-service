package com.mihir.microservices.mcpservice.integration;

import com.mihir.microservices.mcpservice.configuration.FeignClientConfig;
import com.mihir.microservices.mcpservice.dto.SearchBranchResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Feign Client for the ICICI Prudential AMC Branch Search Service.
 * Calls the public smart search API to find branch locations and documents.
 * No authentication required - this is a public API.
 */
@FeignClient(
        name = "branchSearchClient",
        url = "${mcp.service.branch-search-url}",
        configuration = FeignClientConfig.class
)
public interface BranchSearchClient {

    /**
     * Searches for branch locations and documents using smart search.
     *
     * @param text the search query text (e.g., "andheri")
     * @return SearchBranchResponse with branch info and document results
     */
    @GetMapping("/api/bff/v1/search/smart_search/query")
    SearchBranchResponse searchBranch(@RequestParam("text") String text);

}
