package com.Reddit.RedditAPI.dto;

import java.util.Locale;

public record SubscribeRequest(
        String subreddit,
        String action
) {
    public SubscribeRequest {
        if (subreddit == null || subreddit.isBlank()) {
            throw new IllegalArgumentException("subreddit must not be blank");
        }
        String normalizedAction = action == null ? "" : action.trim().toLowerCase(Locale.ROOT);
        if (!normalizedAction.equals("sub") && !normalizedAction.equals("unsub")) {
            throw new IllegalArgumentException("action must be 'sub' or 'unsub'");
        }
        action = normalizedAction;
    }
}
