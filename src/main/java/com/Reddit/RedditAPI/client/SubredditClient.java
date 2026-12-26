package com.Reddit.RedditAPI.client;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.Reddit.RedditAPI.dto.ListingParams;
import com.Reddit.RedditAPI.dto.SubscribeRequest;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

public class SubredditClient {

    private static final Set<String> VALID_MINE_TYPES = Set.of("subscriber", "contributor", "moderator", "streams");

    private final RedditHttpClient httpClient;

    public SubredditClient(RedditHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public JsonNode getAbout(String subreddit) {
        if (subreddit == null || subreddit.isBlank()) {
            throw new IllegalArgumentException("subreddit must not be blank");
        }
        return httpClient.get("/r/" + subreddit + "/about");
    }

    public JsonNode getMine(String where, ListingParams params) {
        String normalized = where == null ? "" : where.trim().toLowerCase(Locale.ROOT);
        if (!VALID_MINE_TYPES.contains(normalized)) {
            throw new IllegalArgumentException("where must be one of: " + VALID_MINE_TYPES);
        }
        ListingParams effective = params != null ? params : ListingParams.defaults();
        return httpClient.get("/subreddits/mine/" + normalized, effective.toQueryParams());
    }

    public JsonNode search(String query, Integer limit, String after) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("query must not be blank");
        }
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("q", query);
        if (limit != null) {
            if (limit < 1 || limit > 100) {
                throw new IllegalArgumentException("limit must be between 1 and 100");
            }
            params.put("limit", limit);
        }
        if (after != null && !after.isBlank()) {
            params.put("after", after);
        }
        return httpClient.get("/subreddits/search", params);
    }

    public JsonNode subscribe(SubscribeRequest request) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("sr_name", request.subreddit());
        form.add("action", request.action());
        return httpClient.postForm("/api/subscribe", form);
    }
}
