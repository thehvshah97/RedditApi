package com.Reddit.RedditAPI.dto;

public record ThingIdRequest(String id) {
    public ThingIdRequest {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
    }
}
