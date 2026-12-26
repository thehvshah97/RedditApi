package com.Reddit.RedditAPI.client;

import com.Reddit.RedditAPI.dto.SearchParams;
import com.fasterxml.jackson.databind.JsonNode;

public class SearchClient {

    private final RedditHttpClient httpClient;

    public SearchClient(RedditHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public JsonNode search(SearchParams params) {
        return httpClient.get("/search", params.toQueryParams(false));
    }

    public JsonNode searchInSubreddit(String subreddit, SearchParams params) {
        if (subreddit == null || subreddit.isBlank()) {
            throw new IllegalArgumentException("subreddit must not be blank");
        }
        return httpClient.get("/r/" + subreddit + "/search", params.toQueryParams(true));
    }
}
