package com.Reddit.RedditAPI.auth;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import java.util.stream.Collectors;

import com.Reddit.RedditAPI.config.AuthType;
import com.Reddit.RedditAPI.config.RedditProperties;
import com.Reddit.RedditAPI.exception.RedditApiException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

public class RedditTokenManager {

    private final RedditProperties properties;
    private final RestClient restClient;
    private final Clock clock;

    private volatile CachedToken cachedToken;
    private volatile String currentRefreshToken;

    public RedditTokenManager(RedditProperties properties, RestClient.Builder restClientBuilder) {
        this(properties, restClientBuilder, Clock.systemUTC());
    }

    public RedditTokenManager(RedditProperties properties, RestClient.Builder restClientBuilder, Clock clock) {
        this.properties = properties;
        this.restClient = restClientBuilder.build();
        this.clock = clock;
        this.currentRefreshToken = properties.getRefreshToken();
    }

    public String getAccessToken() {
        CachedToken token = cachedToken;
        if (token != null && !token.isExpired(clock.instant())) {
            return token.accessToken();
        }
        synchronized (this) {
            token = cachedToken;
            if (token != null && !token.isExpired(clock.instant())) {
                return token.accessToken();
            }
            OAuthTokenResponse response = fetchTokenForConfiguredFlow();
            return cacheAndReturn(response).accessToken();
        }
    }

    public String getTokenType() {
        CachedToken token = cachedToken;
        if (token != null && StringUtils.hasText(token.tokenType())) {
            return token.tokenType();
        }
        return StringUtils.hasText(properties.getTokenType())
                ? properties.getTokenType()
                : RedditProperties.DEFAULT_TOKEN_TYPE;
    }

    public void invalidateToken() {
        synchronized (this) {
            cachedToken = null;
        }
    }

    public String getRefreshToken() {
        return currentRefreshToken;
    }

    public String buildAuthorizationUrl(String state, boolean permanent) {
        return buildAuthorizationUrl(state, permanent, properties.getScopes());
    }

    public String buildAuthorizationUrl(String state, boolean permanent, String scopes) {
        requireConfigured(properties.getClientId(), "reddit.client-id");
        requireConfigured(properties.getRedirectUri(), "reddit.redirect-uri");
        if (!StringUtils.hasText(state)) {
            throw new IllegalArgumentException("state must not be blank");
        }
        String normalizedScopes = normalizeScopes(scopes);
        if (!StringUtils.hasText(normalizedScopes)) {
            throw new IllegalArgumentException("At least one OAuth scope is required");
        }

        return UriComponentsBuilder.fromHttpUrl(properties.getAuthorizeUrl())
                .queryParam("client_id", properties.getClientId())
                .queryParam("response_type", "code")
                .queryParam("state", state)
                .queryParam("redirect_uri", properties.getRedirectUri())
                .queryParam("duration", permanent ? "permanent" : "temporary")
                .queryParam("scope", normalizedScopes)
                .build()
                .encode()
                .toUriString();
    }

    public OAuthTokenResponse exchangeAuthorizationCode(String code) {
        if (!StringUtils.hasText(code)) {
            throw new IllegalArgumentException("Authorization code must not be blank");
        }
        requireConfigured(properties.getRedirectUri(), "reddit.redirect-uri");

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "authorization_code");
        form.add("code", code);
        form.add("redirect_uri", properties.getRedirectUri());

        OAuthTokenResponse response = requestToken(form);
        synchronized (this) {
            cacheAndReturn(response);
        }
        return response;
    }

    public OAuthTokenResponse refreshAccessToken(String refreshToken) {
        String tokenToUse = StringUtils.hasText(refreshToken) ? refreshToken : currentRefreshToken;
        if (!StringUtils.hasText(tokenToUse)) {
            throw new IllegalStateException("No refresh token available. Complete the authorization code flow first.");
        }

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "refresh_token");
        form.add("refresh_token", tokenToUse);

        OAuthTokenResponse response = requestToken(form);
        synchronized (this) {
            cacheAndReturn(response);
        }
        return response;
    }

    private OAuthTokenResponse fetchTokenForConfiguredFlow() {
        AuthType authType = properties.getAuthType();
        return switch (authType) {
            case PASSWORD -> fetchPasswordGrantToken();
            case CLIENT_CREDENTIALS -> fetchClientCredentialsToken();
            case AUTHORIZATION_CODE -> {
                if (!StringUtils.hasText(currentRefreshToken)) {
                    throw new IllegalStateException(
                            "AUTHORIZATION_CODE flow requires exchanging an authorization code or configuring reddit.refresh-token");
                }
                MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
                form.add("grant_type", "refresh_token");
                form.add("refresh_token", currentRefreshToken);
                yield requestToken(form);
            }
        };
    }

    private OAuthTokenResponse fetchPasswordGrantToken() {
        requireConfigured(properties.getUsername(), "reddit.username");
        requireConfigured(properties.getPassword(), "reddit.password");

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("username", properties.getUsername());
        form.add("password", properties.getPassword());
        return requestToken(form);
    }

    private OAuthTokenResponse fetchClientCredentialsToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        return requestToken(form);
    }

    private OAuthTokenResponse requestToken(MultiValueMap<String, String> form) {
        requireConfigured(properties.getClientId(), "reddit.client-id");
        requireConfigured(properties.getClientSecret(), "reddit.client-secret");

        String basicAuth = Base64.getEncoder().encodeToString(
                (properties.getClientId() + ":" + properties.getClientSecret()).getBytes(StandardCharsets.UTF_8)
        );

        try {
            OAuthTokenResponse response = restClient.post()
                    .uri(properties.getAccessTokenUrl())
                    .header(HttpHeaders.AUTHORIZATION, "Basic " + basicAuth)
                    .header(HttpHeaders.USER_AGENT, properties.getUserAgent())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(OAuthTokenResponse.class);

            if (response == null) {
                throw new RedditApiException("Empty OAuth token response from Reddit");
            }
            if (StringUtils.hasText(response.error())) {
                String details = StringUtils.hasText(response.errorDescription())
                        ? response.error() + ": " + response.errorDescription()
                        : response.error();
                throw new RedditApiException("Reddit OAuth error: " + details, HttpStatus.UNAUTHORIZED, details);
            }
            if (!StringUtils.hasText(response.accessToken())) {
                throw new RedditApiException("Reddit OAuth response did not include an access_token");
            }
            return response;
        } catch (RestClientResponseException ex) {
            throw new RedditApiException(
                    "Failed to obtain Reddit OAuth access token: HTTP " + ex.getStatusCode().value(),
                    ex.getStatusCode(),
                    ex.getResponseBodyAsString()
            );
        }
    }

    private CachedToken cacheAndReturn(OAuthTokenResponse response) {
        long expiresIn = response.expiresIn() != null ? response.expiresIn() : 3600L;
        long buffer = Math.min(properties.getTokenExpiryBufferSeconds(), Math.max(0L, expiresIn - 1));
        Instant expiresAt = clock.instant().plusSeconds(Math.max(1L, expiresIn - buffer));
        String tokenType = StringUtils.hasText(response.tokenType())
                ? response.tokenType()
                : properties.getTokenType();

        CachedToken token = new CachedToken(response.accessToken(), tokenType, expiresAt);
        this.cachedToken = token;
        if (StringUtils.hasText(response.refreshToken())) {
            this.currentRefreshToken = response.refreshToken();
        }
        return token;
    }

    private static void requireConfigured(String value, String propertyName) {
        if (!StringUtils.hasText(value)) {
            throw new IllegalStateException("Missing required Reddit configuration property: " + propertyName);
        }
    }

    private static String normalizeScopes(String scopes) {
        if (!StringUtils.hasText(scopes)) {
            return "";
        }
        return Arrays.stream(scopes.split("[,\\s]+"))
                .filter(StringUtils::hasText)
                .collect(Collectors.joining(" "));
    }

    private record CachedToken(String accessToken, String tokenType, Instant expiresAt) {
        boolean isExpired(Instant now) {
            return !now.isBefore(expiresAt);
        }
    }
}
