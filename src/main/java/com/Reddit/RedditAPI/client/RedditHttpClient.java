package com.Reddit.RedditAPI.client;

import java.net.URI;
import java.util.Map;
import java.util.function.Supplier;

import com.Reddit.RedditAPI.auth.RedditTokenManager;
import com.Reddit.RedditAPI.config.RedditProperties;
import com.Reddit.RedditAPI.exception.RedditApiException;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

public class RedditHttpClient {

    private final RedditProperties properties;
    private final RedditTokenManager tokenManager;
    private final RestClient restClient;

    public RedditHttpClient(
            RedditProperties properties,
            RedditTokenManager tokenManager,
            RestClient.Builder restClientBuilder
    ) {
        this.properties = properties;
        this.tokenManager = tokenManager;
        this.restClient = restClientBuilder.build();
    }

    public JsonNode get(String path) {
        return get(path, null);
    }

    public JsonNode get(String path, Map<String, ?> queryParams) {
        URI uri = buildUri(path, queryParams);
        return executeWithAuthRetry(() -> restClient.get()
                .uri(uri)
                .headers(this::applyHeaders)
                .retrieve()
                .body(JsonNode.class));
    }

    public JsonNode postForm(String path, MultiValueMap<String, String> form) {
        URI uri = buildUri(path, null);
        return executeWithAuthRetry(() -> restClient.post()
                .uri(uri)
                .headers(this::applyHeaders)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(JsonNode.class));
    }

    public JsonNode patchJson(String path, Object body) {
        URI uri = buildUri(path, null);
        return executeWithAuthRetry(() -> restClient.patch()
                .uri(uri)
                .headers(this::applyHeaders)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(JsonNode.class));
    }

    private JsonNode executeWithAuthRetry(Supplier<JsonNode> call) {
        try {
            return call.get();
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == HttpStatus.UNAUTHORIZED.value()) {
                tokenManager.invalidateToken();
                try {
                    return call.get();
                } catch (RestClientResponseException retryEx) {
                    throw toApiException(retryEx);
                }
            }
            throw toApiException(ex);
        }
    }

    private void applyHeaders(HttpHeaders headers) {
        String token = tokenManager.getAccessToken();
        String tokenType = tokenManager.getTokenType();
        headers.set(HttpHeaders.AUTHORIZATION, tokenType + " " + token);
        headers.set(HttpHeaders.USER_AGENT, properties.getUserAgent());
    }

    private URI buildUri(String path, Map<String, ?> queryParams) {
        String normalizedPath = path.startsWith("/") ? path : "/" + path;
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(properties.getBaseUrl() + normalizedPath);
        if (queryParams != null) {
            queryParams.forEach((key, value) -> {
                if (value != null) {
                    builder.queryParam(key, value);
                }
            });
        }
        return builder.build().encode().toUri();
    }

    private static RedditApiException toApiException(RestClientResponseException ex) {
        return new RedditApiException(
                "Reddit API request failed with HTTP " + ex.getStatusCode().value(),
                ex.getStatusCode(),
                ex.getResponseBodyAsString()
        );
    }
}
