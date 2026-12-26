package com.Reddit.RedditAPI.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "reddit")
public class RedditProperties {

    public static final String DEFAULT_BASE_URL = "https://oauth.reddit.com";
    public static final String DEFAULT_ACCESS_TOKEN_URL = "https://www.reddit.com/api/v1/access_token";
    public static final String DEFAULT_AUTHORIZE_URL = "https://www.reddit.com/api/v1/authorize";
    public static final String DEFAULT_TOKEN_TYPE = "Bearer";
    public static final String DEFAULT_SCOPES = "identity,read,submit,edit,save,vote,subscribe,mysubreddits,privatemessages,account";
    public static final long DEFAULT_EXPIRY_BUFFER_SECONDS = 60L;

    private AuthType authType = AuthType.PASSWORD;
    private String clientId;
    private String clientSecret;
    private String username;
    private String password;
    private String redirectUri;
    private String refreshToken;
    private String scopes = DEFAULT_SCOPES;
    private String userAgent = "java:com.Reddit.RedditAPI:v1.0.0";
    private String baseUrl = DEFAULT_BASE_URL;
    private String accessTokenUrl = DEFAULT_ACCESS_TOKEN_URL;
    private String authorizeUrl = DEFAULT_AUTHORIZE_URL;
    private String tokenType = DEFAULT_TOKEN_TYPE;
    private long tokenExpiryBufferSeconds = DEFAULT_EXPIRY_BUFFER_SECONDS;

    public AuthType getAuthType() {
        return authType;
    }

    public void setAuthType(AuthType authType) {
        this.authType = authType != null ? authType : AuthType.PASSWORD;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRedirectUri() {
        return redirectUri;
    }

    public void setRedirectUri(String redirectUri) {
        this.redirectUri = redirectUri;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getScopes() {
        return scopes;
    }

    public void setScopes(String scopes) {
        this.scopes = scopes;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getBaseUrl() {
        return stripTrailingSlash(baseUrl);
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getAccessTokenUrl() {
        return stripTrailingSlash(accessTokenUrl);
    }

    public void setAccessTokenUrl(String accessTokenUrl) {
        this.accessTokenUrl = accessTokenUrl;
    }

    public String getAuthorizeUrl() {
        return stripTrailingSlash(authorizeUrl);
    }

    public void setAuthorizeUrl(String authorizeUrl) {
        this.authorizeUrl = authorizeUrl;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public long getTokenExpiryBufferSeconds() {
        return tokenExpiryBufferSeconds;
    }

    public void setTokenExpiryBufferSeconds(long tokenExpiryBufferSeconds) {
        this.tokenExpiryBufferSeconds = Math.max(0L, tokenExpiryBufferSeconds);
    }

    private static String stripTrailingSlash(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }
}
