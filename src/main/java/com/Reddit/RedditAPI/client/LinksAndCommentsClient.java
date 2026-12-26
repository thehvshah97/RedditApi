package com.Reddit.RedditAPI.client;

import java.util.LinkedHashMap;
import java.util.Map;

import com.Reddit.RedditAPI.dto.CommentRequest;
import com.Reddit.RedditAPI.dto.EditTextRequest;
import com.Reddit.RedditAPI.dto.SubmitPostRequest;
import com.Reddit.RedditAPI.dto.VoteRequest;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

public class LinksAndCommentsClient {

    private final RedditHttpClient httpClient;

    public LinksAndCommentsClient(RedditHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public JsonNode submit(SubmitPostRequest request) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("api_type", "json");
        form.add("sr", request.subreddit());
        form.add("title", request.title());
        form.add("kind", request.kind());
        if ("link".equals(request.kind())) {
            form.add("url", request.url());
        } else {
            form.add("text", request.text());
        }
        if (request.resubmit() != null) {
            form.add("resubmit", request.resubmit().toString());
        }
        if (request.nsfw() != null) {
            form.add("nsfw", request.nsfw().toString());
        }
        if (request.spoiler() != null) {
            form.add("spoiler", request.spoiler().toString());
        }
        return httpClient.postForm("/api/submit", form);
    }

    public JsonNode comment(CommentRequest request) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("api_type", "json");
        form.add("thing_id", request.thingId());
        form.add("text", request.text());
        return httpClient.postForm("/api/comment", form);
    }

    public JsonNode editText(EditTextRequest request) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("api_type", "json");
        form.add("thing_id", request.thingId());
        form.add("text", request.text());
        return httpClient.postForm("/api/editusertext", form);
    }

    public JsonNode delete(String thingId) {
        if (thingId == null || thingId.isBlank()) {
            throw new IllegalArgumentException("thingId must not be blank");
        }
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("id", thingId);
        return httpClient.postForm("/api/del", form);
    }

    public JsonNode vote(VoteRequest request) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("id", request.thingId());
        form.add("dir", String.valueOf(request.direction()));
        return httpClient.postForm("/api/vote", form);
    }

    public JsonNode save(String thingId, String category) {
        if (thingId == null || thingId.isBlank()) {
            throw new IllegalArgumentException("thingId must not be blank");
        }
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("id", thingId);
        if (category != null && !category.isBlank()) {
            form.add("category", category);
        }
        return httpClient.postForm("/api/save", form);
    }

    public JsonNode unsave(String thingId) {
        if (thingId == null || thingId.isBlank()) {
            throw new IllegalArgumentException("thingId must not be blank");
        }
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("id", thingId);
        return httpClient.postForm("/api/unsave", form);
    }

    public JsonNode getComments(String subreddit, String articleId, String sort, Integer limit, Integer depth) {
        if (subreddit == null || subreddit.isBlank()) {
            throw new IllegalArgumentException("subreddit must not be blank");
        }
        if (articleId == null || articleId.isBlank()) {
            throw new IllegalArgumentException("articleId must not be blank");
        }
        Map<String, Object> query = new LinkedHashMap<>();
        if (sort != null && !sort.isBlank()) {
            query.put("sort", sort);
        }
        if (limit != null) {
            query.put("limit", limit);
        }
        if (depth != null) {
            query.put("depth", depth);
        }
        return httpClient.get("/r/" + subreddit + "/comments/" + articleId, query);
    }
}
