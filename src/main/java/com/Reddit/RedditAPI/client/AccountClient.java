package com.Reddit.RedditAPI.client;

import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;

public class AccountClient {

    private final RedditHttpClient httpClient;

    public AccountClient(RedditHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public JsonNode getMe() {
        return httpClient.get("/api/v1/me");
    }

    public JsonNode getKarma() {
        return httpClient.get("/api/v1/me/karma");
    }

    public JsonNode getTrophies() {
        return httpClient.get("/api/v1/me/trophies");
    }

    public JsonNode getPrefs() {
        return httpClient.get("/api/v1/me/prefs");
    }

    public JsonNode updatePrefs(Map<String, Object> preferences) {
        if (preferences == null || preferences.isEmpty()) {
            throw new IllegalArgumentException("preferences must not be empty");
        }
        return httpClient.patchJson("/api/v1/me/prefs", preferences);
    }

    public JsonNode getFriends() {
        return httpClient.get("/api/v1/me/friends");
    }
}
