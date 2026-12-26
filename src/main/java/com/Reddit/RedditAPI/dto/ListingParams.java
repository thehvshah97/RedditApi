package com.Reddit.RedditAPI.dto;

import java.util.LinkedHashMap;
import java.util.Map;

public record ListingParams(
        Integer limit,
        String after,
        String before,
        String t
) {
    public ListingParams {
        if (limit != null && (limit < 1 || limit > 100)) {
            throw new IllegalArgumentException("limit must be between 1 and 100");
        }
    }

    public static ListingParams defaults() {
        return new ListingParams(25, null, null, null);
    }

    public Map<String, Object> toQueryParams() {
        Map<String, Object> params = new LinkedHashMap<>();
        if (limit != null) {
            params.put("limit", limit);
        }
        if (after != null && !after.isBlank()) {
            params.put("after", after);
        }
        if (before != null && !before.isBlank()) {
            params.put("before", before);
        }
        if (t != null && !t.isBlank()) {
            params.put("t", t);
        }
        return params;
    }
}
