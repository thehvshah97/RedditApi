package com.Reddit.RedditAPI.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import com.Reddit.RedditAPI.auth.OAuthTokenResponse;
import com.Reddit.RedditAPI.auth.RedditTokenManager;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final RedditTokenManager tokenManager;

    public AuthController(RedditTokenManager tokenManager) {
        this.tokenManager = tokenManager;
    }

    @GetMapping("/authorize-url")
    public Map<String, String> getAuthorizeUrl(
            @RequestParam(required = false) String state,
            @RequestParam(defaultValue = "true") boolean permanent,
            @RequestParam(required = false) String scopes
    ) {
        String effectiveState = (state != null && !state.isBlank()) ? state : UUID.randomUUID().toString();
        String url = scopes != null && !scopes.isBlank()
                ? tokenManager.buildAuthorizationUrl(effectiveState, permanent, scopes)
                : tokenManager.buildAuthorizationUrl(effectiveState, permanent);
        return Map.of("state", effectiveState, "authorizeUrl", url);
    }

    @GetMapping("/callback")
    public Map<String, Object> handleCallback(
            @RequestParam String code,
            @RequestParam(required = false) String state
    ) {
        OAuthTokenResponse response = tokenManager.exchangeAuthorizationCode(code);
        Map<String, Object> result = tokenMetadata(response);
        if (state != null) {
            result.put("state", state);
        }
        return result;
    }

    @PostMapping("/token/refresh")
    public Map<String, Object> refreshToken(@RequestParam(required = false) String refreshToken) {
        OAuthTokenResponse response = tokenManager.refreshAccessToken(refreshToken);
        return tokenMetadata(response);
    }

    private static Map<String, Object> tokenMetadata(OAuthTokenResponse response) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("authenticated", true);
        result.put("tokenType", response.tokenType());
        result.put("expiresIn", response.expiresIn());
        result.put("scope", response.scope());
        result.put("hasRefreshToken", response.refreshToken() != null && !response.refreshToken().isBlank());
        return result;
    }
}
