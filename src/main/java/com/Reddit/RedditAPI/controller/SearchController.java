package com.Reddit.RedditAPI.controller;

import com.Reddit.RedditAPI.client.SearchClient;
import com.Reddit.RedditAPI.dto.SearchParams;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/search")
public class SearchController {

    private final SearchClient searchClient;

    public SearchController(SearchClient searchClient) {
        this.searchClient = searchClient;
    }

    @GetMapping
    public JsonNode search(
            @RequestParam String q,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String t,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String after,
            @RequestParam(required = false) String before,
            @RequestParam(required = false) Boolean restrictSr
    ) {
        return searchClient.search(new SearchParams(q, sort, t, limit, after, before, restrictSr));
    }

    @GetMapping("/r/{subreddit}")
    public JsonNode searchInSubreddit(
            @PathVariable String subreddit,
            @RequestParam String q,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String t,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String after,
            @RequestParam(required = false) String before,
            @RequestParam(required = false) Boolean restrictSr
    ) {
        return searchClient.searchInSubreddit(subreddit, new SearchParams(q, sort, t, limit, after, before, restrictSr));
    }
}
