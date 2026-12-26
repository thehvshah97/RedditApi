package com.Reddit.RedditAPI.dto;

import java.util.LinkedHashMap;
import java.util.Map;

public record SearchParams(
        String query,
        String sort,
        String t,
        Integer limit,
        String after,
        String before,
        Boolean restrictSr
) {
    public SearchParams {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("query must not be blank");
        }
        if (limit != null && (limit < 1 || limit > 100)) {
            throw new IllegalArgumentException("limit must be between 1 and 100");
        }
    }

    public Map<String, Object> toQueryParams(boolean defaultRestrictSr) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("q", query);
        if (sort != null && !sort.isBlank()) {
            params.put("sort", sort);
        }
        if (t != null && !t.isBlank()) {
            params.put("t", t);
        }
        if (limit != null) {
            params.put("limit", limit);
        }
        if (after != null && !after.isBlank()) {
            params.put("after", after);
        }
        if (before != null && !before.isBlank()) {
            params.put("before", before);
        }
        boolean effectiveRestrict = restrictSr != null ? restrictSr : defaultRestrictSr;
        params.put("restrict_sr", effectiveRestrict ? "on" : "off");
        return params;
    }
}
