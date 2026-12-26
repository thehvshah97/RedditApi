package com.Reddit.RedditAPI.controller;

import com.Reddit.RedditAPI.client.LinksAndCommentsClient;
import com.Reddit.RedditAPI.dto.CommentRequest;
import com.Reddit.RedditAPI.dto.EditTextRequest;
import com.Reddit.RedditAPI.dto.SubmitPostRequest;
import com.Reddit.RedditAPI.dto.ThingIdRequest;
import com.Reddit.RedditAPI.dto.VoteRequest;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class LinksAndCommentsController {

    private final LinksAndCommentsClient linksAndCommentsClient;

    public LinksAndCommentsController(LinksAndCommentsClient linksAndCommentsClient) {
        this.linksAndCommentsClient = linksAndCommentsClient;
    }

    @PostMapping("/submit")
    public JsonNode submit(@RequestBody SubmitPostRequest request) {
        return linksAndCommentsClient.submit(request);
    }

    @PostMapping("/comment")
    public JsonNode comment(@RequestBody CommentRequest request) {
        return linksAndCommentsClient.comment(request);
    }

    @PatchMapping("/edit")
    public JsonNode editText(@RequestBody EditTextRequest request) {
        return linksAndCommentsClient.editText(request);
    }

    @DeleteMapping("/things/{thingId}")
    public JsonNode delete(@PathVariable String thingId) {
        return linksAndCommentsClient.delete(thingId);
    }

    @PostMapping("/vote")
    public JsonNode vote(@RequestBody VoteRequest request) {
        return linksAndCommentsClient.vote(request);
    }

    @PostMapping("/save")
    public JsonNode save(
            @RequestBody ThingIdRequest request,
            @RequestParam(required = false) String category
    ) {
        return linksAndCommentsClient.save(request.id(), category);
    }

    @PostMapping("/unsave")
    public JsonNode unsave(@RequestBody ThingIdRequest request) {
        return linksAndCommentsClient.unsave(request.id());
    }

    @GetMapping("/r/{subreddit}/comments/{articleId}")
    public JsonNode getComments(
            @PathVariable String subreddit,
            @PathVariable String articleId,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) Integer depth
    ) {
        return linksAndCommentsClient.getComments(subreddit, articleId, sort, limit, depth);
    }
}
