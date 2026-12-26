package com.Reddit.RedditAPI.client;

import java.util.Locale;
import java.util.Set;

import com.Reddit.RedditAPI.dto.ListingParams;
import com.fasterxml.jackson.databind.JsonNode;

public class ListingsClient {

    private static final Set<String> VALID_SORTS = Set.of("hot", "new", "top", "rising", "best", "controversial");

    private final RedditHttpClient httpClient;

    public ListingsClient(RedditHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public JsonNode getListing(String sort, ListingParams params) {
        String normalizedSort = validateSort(sort);
        ListingParams effective = params != null ? params : ListingParams.defaults();
        return httpClient.get("/" + normalizedSort, effective.toQueryParams());
    }

    public JsonNode getSubredditListing(String subreddit, String sort, ListingParams params) {
        if (subreddit == null || subreddit.isBlank()) {
            throw new IllegalArgumentException("subreddit must not be blank");
        }
        String normalizedSort = validateSort(sort);
        ListingParams effective = params != null ? params : ListingParams.defaults();
        return httpClient.get("/r/" + subreddit + "/" + normalizedSort, effective.toQueryParams());
    }

    private static String validateSort(String sort) {
        String normalized = sort == null ? "" : sort.trim().toLowerCase(Locale.ROOT);
        if (!VALID_SORTS.contains(normalized)) {
            throw new IllegalArgumentException("sort must be one of: " + VALID_SORTS);
        }
        return normalized;
    }
}
