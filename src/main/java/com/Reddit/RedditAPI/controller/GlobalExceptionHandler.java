package com.Reddit.RedditAPI.controller;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import com.Reddit.RedditAPI.exception.RedditApiException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RedditApiException.class)
    public ResponseEntity<Map<String, Object>> handleRedditApiException(RedditApiException ex) {
        HttpStatusCode status = ex.getStatusCode() != null ? ex.getStatusCode() : HttpStatus.BAD_GATEWAY;
        Map<String, Object> body = errorBody(status.value(), ex.getMessage());
        if (ex.getResponseBody() != null && !ex.getResponseBody().isBlank()) {
            body.put("details", ex.getResponseBody());
        }
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(errorBody(HttpStatus.BAD_REQUEST.value(), ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalState(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.PRECONDITION_FAILED)
                .body(errorBody(HttpStatus.PRECONDITION_FAILED.value(), ex.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadableBody(HttpMessageNotReadableException ex) {
        Throwable cause = ex.getMostSpecificCause();
        String message = cause != null && cause.getMessage() != null
                ? cause.getMessage()
                : "Invalid request body";
        return ResponseEntity.badRequest().body(errorBody(HttpStatus.BAD_REQUEST.value(), message));
    }

    private static Map<String, Object> errorBody(int status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status);
        body.put("error", message);
        return body;
    }
}
