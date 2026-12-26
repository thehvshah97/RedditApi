package com.Reddit.RedditAPI.controller;

import java.util.Map;

import com.Reddit.RedditAPI.client.AccountClient;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/account")
public class AccountController {

    private final AccountClient accountClient;

    public AccountController(AccountClient accountClient) {
        this.accountClient = accountClient;
    }

    @GetMapping("/me")
    public JsonNode getMe() {
        return accountClient.getMe();
    }

    @GetMapping("/karma")
    public JsonNode getKarma() {
        return accountClient.getKarma();
    }

    @GetMapping("/trophies")
    public JsonNode getTrophies() {
        return accountClient.getTrophies();
    }

    @GetMapping("/prefs")
    public JsonNode getPrefs() {
        return accountClient.getPrefs();
    }

    @PatchMapping("/prefs")
    public JsonNode updatePrefs(@RequestBody Map<String, Object> preferences) {
        return accountClient.updatePrefs(preferences);
    }

    @GetMapping("/friends")
    public JsonNode getFriends() {
        return accountClient.getFriends();
    }
}
