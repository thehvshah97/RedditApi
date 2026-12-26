package com.Reddit.RedditAPI.dto;

public record VoteRequest(
        String thingId,
        int direction
) {
    public VoteRequest {
        if (thingId == null || thingId.isBlank()) {
            throw new IllegalArgumentException("thingId must not be blank");
        }
        if (direction != -1 && direction != 0 && direction != 1) {
            throw new IllegalArgumentException("direction must be -1, 0, or 1");
        }
    }
}
