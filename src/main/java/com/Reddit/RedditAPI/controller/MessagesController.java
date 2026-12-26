package com.Reddit.RedditAPI.controller;

import com.Reddit.RedditAPI.client.MessagesClient;
import com.Reddit.RedditAPI.dto.ComposeMessageRequest;
import com.Reddit.RedditAPI.dto.ListingParams;
import com.Reddit.RedditAPI.dto.ThingIdRequest;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/messages")
public class MessagesController {

    private final MessagesClient messagesClient;

    public MessagesController(MessagesClient messagesClient) {
        this.messagesClient = messagesClient;
    }

    @GetMapping("/{where}")
    public JsonNode getMessages(
            @PathVariable String where,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String after,
            @RequestParam(required = false) String before
    ) {
        return messagesClient.getMessages(where, new ListingParams(limit, after, before, null));
    }

    @PostMapping("/compose")
    public JsonNode compose(@RequestBody ComposeMessageRequest request) {
        return messagesClient.compose(request);
    }

    @PostMapping("/read")
    public JsonNode markRead(@RequestBody ThingIdRequest request) {
        return messagesClient.markRead(request.id());
    }

    @PostMapping("/unread")
    public JsonNode markUnread(@RequestBody ThingIdRequest request) {
        return messagesClient.markUnread(request.id());
    }
}
