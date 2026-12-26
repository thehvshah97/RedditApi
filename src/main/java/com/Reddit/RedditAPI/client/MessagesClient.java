package com.Reddit.RedditAPI.client;

import java.util.Locale;
import java.util.Set;

import com.Reddit.RedditAPI.dto.ComposeMessageRequest;
import com.Reddit.RedditAPI.dto.ListingParams;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

public class MessagesClient {

    private static final Set<String> VALID_FOLDERS = Set.of("inbox", "unread", "sent", "messages", "comments", "selfreply", "mentions");

    private final RedditHttpClient httpClient;

    public MessagesClient(RedditHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public JsonNode getMessages(String where, ListingParams params) {
        String normalized = where == null ? "" : where.trim().toLowerCase(Locale.ROOT);
        if (!VALID_FOLDERS.contains(normalized)) {
            throw new IllegalArgumentException("where must be one of: " + VALID_FOLDERS);
        }
        ListingParams effective = params != null ? params : ListingParams.defaults();
        return httpClient.get("/message/" + normalized, effective.toQueryParams());
    }

    public JsonNode compose(ComposeMessageRequest request) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("api_type", "json");
        form.add("to", request.to());
        form.add("subject", request.subject());
        form.add("text", request.text());
        return httpClient.postForm("/api/compose", form);
    }

    public JsonNode markRead(String thingId) {
        if (thingId == null || thingId.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("id", thingId);
        return httpClient.postForm("/api/read_message", form);
    }

    public JsonNode markUnread(String thingId) {
        if (thingId == null || thingId.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("id", thingId);
        return httpClient.postForm("/api/unread_message", form);
    }
}
