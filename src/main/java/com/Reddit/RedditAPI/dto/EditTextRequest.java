package com.Reddit.RedditAPI.dto;

public record EditTextRequest(
        String thingId,
        String text
) {
    public EditTextRequest {
        if (thingId == null || thingId.isBlank()) {
            throw new IllegalArgumentException("thingId must not be blank");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("text must not be blank");
        }
    }
}
