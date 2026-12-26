package com.Reddit.RedditAPI.exception;

import org.springframework.http.HttpStatusCode;

public class RedditApiException extends RuntimeException {

    private final HttpStatusCode statusCode;
    private final String responseBody;

    public RedditApiException(String message) {
        super(message);
        this.statusCode = null;
        this.responseBody = null;
    }

    public RedditApiException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = null;
        this.responseBody = null;
    }

    public RedditApiException(String message, HttpStatusCode statusCode, String responseBody) {
        super(message);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public HttpStatusCode getStatusCode() {
        return statusCode;
    }

    public String getResponseBody() {
        return responseBody;
    }
}
