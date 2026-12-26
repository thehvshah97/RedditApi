package com.Reddit.RedditAPI.config;

public enum AuthType {
    /**
     * Script app flow using Reddit account username and password.
     */
    PASSWORD,
    /**
     * App-only read-only OAuth2 flow using client_id and client_secret.
     */
    CLIENT_CREDENTIALS,
    /**
     * User-authorized web app OAuth2 flow using authorize URL, code exchange, and refresh tokens.
     */
    AUTHORIZATION_CODE
}
