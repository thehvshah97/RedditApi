package com.Reddit.RedditAPI.controller;

import com.Reddit.RedditAPI.client.SubredditClient;
import com.Reddit.RedditAPI.dto.ListingParams;
import com.Reddit.RedditAPI.dto.SubscribeRequest;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/subreddits")
public class SubredditController {

    private final SubredditClient subredditClient;

    public SubredditController(SubredditClient subredditClient) {
        this.subredditClient = subredditClient;
    }

    @GetMapping("/{subreddit}/about")
    public JsonNode getAbout(@PathVariable String subreddit) {
        return subredditClient.getAbout(subreddit);
    }

    @GetMapping("/mine/{where}")
    public JsonNode getMine(
            @PathVariable String where,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String after,
            @RequestParam(required = false) String before
    ) {
        return subredditClient.getMine(where, new ListingParams(limit, after, before, null));
    }

    @GetMapping("/search")
    public JsonNode search(
            @RequestParam String q,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String after
    ) {
        return subredditClient.search(q, limit, after);
    }

    @PostMapping("/subscribe")
    public JsonNode subscribe(@RequestBody SubscribeRequest request) {
        return subredditClient.subscribe(request);
    }
}
