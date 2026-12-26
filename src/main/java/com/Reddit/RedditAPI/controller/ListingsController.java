package com.Reddit.RedditAPI.controller;

import com.Reddit.RedditAPI.client.ListingsClient;
import com.Reddit.RedditAPI.dto.ListingParams;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/listings")
public class ListingsController {

    private final ListingsClient listingsClient;

    public ListingsController(ListingsClient listingsClient) {
        this.listingsClient = listingsClient;
    }

    @GetMapping("/{sort}")
    public JsonNode getListing(
            @PathVariable String sort,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String after,
            @RequestParam(required = false) String before,
            @RequestParam(required = false) String t
    ) {
        return listingsClient.getListing(sort, new ListingParams(limit, after, before, t));
    }

    @GetMapping("/r/{subreddit}/{sort}")
    public JsonNode getSubredditListing(
            @PathVariable String subreddit,
            @PathVariable String sort,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String after,
            @RequestParam(required = false) String before,
            @RequestParam(required = false) String t
    ) {
        return listingsClient.getSubredditListing(subreddit, sort, new ListingParams(limit, after, before, t));
    }
}
