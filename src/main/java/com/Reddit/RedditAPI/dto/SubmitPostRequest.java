package com.Reddit.RedditAPI.dto;

import java.util.Locale;

public record SubmitPostRequest(
        String subreddit,
        String title,
        String kind,
        String url,
        String text,
        Boolean resubmit,
        Boolean nsfw,
        Boolean spoiler
) {
    public SubmitPostRequest {
        if (subreddit == null || subreddit.isBlank()) {
            throw new IllegalArgumentException("subreddit must not be blank");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        String normalizedKind = kind == null ? "" : kind.trim().toLowerCase(Locale.ROOT);
        if (!normalizedKind.equals("link") && !normalizedKind.equals("self")) {
            throw new IllegalArgumentException("kind must be 'link' or 'self'");
        }
        kind = normalizedKind;
        if (kind.equals("link") && (url == null || url.isBlank())) {
            throw new IllegalArgumentException("url is required when kind is 'link'");
        }
        if (kind.equals("self") && (text == null || text.isBlank())) {
            throw new IllegalArgumentException("text is required when kind is 'self'");
        }
    }
}
