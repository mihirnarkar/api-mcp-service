package com.mihir.microservices.mcpservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO from the Branch Search API.
 * Maps the response from /api/bff/v1/search/smart_search/query?text={query}
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchBranchResponse {

    @JsonProperty("error")
    private Object error;

    @JsonProperty("success")
    private Success success;

    /**
     * Success wrapper containing search result data.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Success {

        @JsonProperty("data")
        private SearchData data;

        @JsonProperty("responseMessage")
        private String responseMessage;
    }

    /**
     * Search data containing documents and category-wise results.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SearchData {

        @JsonProperty("category_wise_results")
        private List<CategoryWiseResult> categoryWiseResults;

        @JsonProperty("documents")
        private List<SearchDocument> documents;

        @JsonProperty("suggestive_search")
        private boolean suggestiveSearch;

        @JsonProperty("totalNumber")
        private int totalNumber;
    }

    /**
     * Category-wise search result grouping.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryWiseResult {

        @JsonProperty("documents")
        private List<SearchDocument> documents;

        @JsonProperty("length")
        private int length;

        @JsonProperty("type")
        private String type;
    }

    /**
     * Individual search document result.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SearchDocument {

        @JsonProperty("category")
        private String category;

        @JsonProperty("cmsUrl")
        private String cmsUrl;

        @JsonProperty("description")
        private String description;

        @JsonProperty("highlights")
        private String highlights;

        @JsonProperty("score")
        private double score;

        @JsonProperty("smart_search_id")
        private String smartSearchId;

        @JsonProperty("textResponse")
        private String textResponse;

        @JsonProperty("title")
        private String title;

        @JsonProperty("type")
        private String type;
    }

}
