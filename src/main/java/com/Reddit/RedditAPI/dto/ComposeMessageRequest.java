package com.Reddit.RedditAPI.dto;

public record ComposeMessageRequest(
        String to,
        String subject,
        String text
) {
    public ComposeMessageRequest {
        if (to == null || to.isBlank()) {
            throw new IllegalArgumentException("to must not be blank");
        }
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("subject must not be blank");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("text must not be blank");
        }
    }
}
