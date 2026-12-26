package com.Reddit.RedditAPI.dto;

public record CommentRequest(
        String thingId,
        String text
) {
    public CommentRequest {
        if (thingId == null || thingId.isBlank()) {
            throw new IllegalArgumentException("thingId must not be blank");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("text must not be blank");
        }
    }
}
