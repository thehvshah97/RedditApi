package com.Reddit.RedditAPI;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Base64;

import com.Reddit.RedditAPI.auth.OAuthTokenResponse;
import com.Reddit.RedditAPI.auth.RedditTokenManager;
import com.Reddit.RedditAPI.config.AuthType;
import com.Reddit.RedditAPI.config.RedditProperties;
import com.Reddit.RedditAPI.exception.RedditApiException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class RedditTokenManagerTest {

    private static final String TOKEN_URL = "https://www.reddit.com/api/v1/access_token";
    private static final String EXPECTED_BASIC = "Basic " + Base64.getEncoder()
            .encodeToString("cid:csecret".getBytes(StandardCharsets.UTF_8));

    @Test
    void passwordGrantCachesTokenAndRefreshesBeforeExpiry() {
        RedditProperties props = baseProperties(AuthType.PASSWORD);
        props.setUsername("alice");
        props.setPassword("s3cr3t");
        props.setTokenExpiryBufferSeconds(60);

        MutableClock clock = new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        server.expect(requestTo(TOKEN_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, EXPECTED_BASIC))
                .andExpect(header(HttpHeaders.USER_AGENT, "java:test-app:v1.0"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(content().string(containsString("grant_type=password")))
                .andExpect(content().string(containsString("username=alice")))
                .andExpect(content().string(containsString("password=s3cr3t")))
                .andRespond(withSuccess(
                        """
                        {"access_token":"tok-1","token_type":"bearer","expires_in":3600,"scope":"*"}
                        """,
                        MediaType.APPLICATION_JSON
                ));

        server.expect(requestTo(TOKEN_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(
                        """
                        {"access_token":"tok-2","token_type":"bearer","expires_in":3600,"scope":"*"}
                        """,
                        MediaType.APPLICATION_JSON
                ));

        RedditTokenManager manager = new RedditTokenManager(props, builder, clock);

        assertEquals("tok-1", manager.getAccessToken());
        // Still valid 50 minutes later -> served from cache
        clock.advanceSeconds(3000);
        assertEquals("tok-1", manager.getAccessToken());
        // At 59 minutes (inside 60s expiry buffer) -> refreshed
        clock.advanceSeconds(540);
        assertEquals("tok-2", manager.getAccessToken());

        server.verify();
    }

    @Test
    void clientCredentialsGrantWorks() {
        RedditProperties props = baseProperties(AuthType.CLIENT_CREDENTIALS);
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        server.expect(requestTo(TOKEN_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().string(containsString("grant_type=client_credentials")))
                .andRespond(withSuccess(
                        """
                        {"access_token":"app-tok","token_type":"bearer","expires_in":3600}
                        """,
                        MediaType.APPLICATION_JSON
                ));

        RedditTokenManager manager = new RedditTokenManager(props, builder);
        assertEquals("app-tok", manager.getAccessToken());
        server.verify();
    }

    @Test
    void authorizationCodeFlowBuildsUrlExchangesAndRefreshes() {
        RedditProperties props = baseProperties(AuthType.AUTHORIZATION_CODE);
        props.setRedirectUri("http://localhost:8080/auth/callback");
        props.setScopes("identity,read");

        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        server.expect(requestTo(TOKEN_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().string(containsString("grant_type=authorization_code")))
                .andExpect(content().string(containsString("code=auth-code-123")))
                .andRespond(withSuccess(
                        """
                        {"access_token":"user-tok-1","token_type":"bearer","expires_in":3600,"refresh_token":"ref-1","scope":"identity read"}
                        """,
                        MediaType.APPLICATION_JSON
                ));

        server.expect(requestTo(TOKEN_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().string(containsString("grant_type=refresh_token")))
                .andExpect(content().string(containsString("refresh_token=ref-1")))
                .andRespond(withSuccess(
                        """
                        {"access_token":"user-tok-2","token_type":"bearer","expires_in":3600,"scope":"identity read"}
                        """,
                        MediaType.APPLICATION_JSON
                ));

        RedditTokenManager manager = new RedditTokenManager(props, builder);

        String authUrl = manager.buildAuthorizationUrl("xyz", true);
        assertTrue(authUrl.startsWith("https://www.reddit.com/api/v1/authorize?"));
        assertTrue(authUrl.contains("client_id=cid"));
        assertTrue(authUrl.contains("state=xyz"));
        assertTrue(authUrl.contains("duration=permanent"));
        assertTrue(authUrl.contains("scope=identity%20read"));

        OAuthTokenResponse exchanged = manager.exchangeAuthorizationCode("auth-code-123");
        assertEquals("user-tok-1", exchanged.accessToken());
        assertEquals("ref-1", manager.getRefreshToken());

        OAuthTokenResponse refreshed = manager.refreshAccessToken(null);
        assertEquals("user-tok-2", refreshed.accessToken());
        // Keeps previous refresh token when Reddit omits it in refresh response
        assertEquals("ref-1", manager.getRefreshToken());
        server.verify();
    }

    @Test
    void oauthErrorPayloadThrowsException() {
        RedditProperties props = baseProperties(AuthType.PASSWORD);
        props.setUsername("alice");
        props.setPassword("wrong");

        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        server.expect(requestTo(TOKEN_URL))
                .andRespond(withSuccess("""
                        {"error":"invalid_grant","error_description":"bad credentials"}
                        """, MediaType.APPLICATION_JSON));

        RedditTokenManager manager = new RedditTokenManager(props, builder);
        RedditApiException ex = assertThrows(RedditApiException.class, manager::getAccessToken);
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        assertTrue(ex.getMessage().contains("invalid_grant"));
        server.verify();
    }

    @Test
    void oauthHttpFailureThrowsExceptionWithStatus() {
        RedditProperties props = baseProperties(AuthType.CLIENT_CREDENTIALS);
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        server.expect(requestTo(TOKEN_URL))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED).body("invalid client"));

        RedditTokenManager manager = new RedditTokenManager(props, builder);
        RedditApiException ex = assertThrows(RedditApiException.class, manager::getAccessToken);
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        assertEquals("invalid client", ex.getResponseBody());
        server.verify();
    }

    private static RedditProperties baseProperties(AuthType authType) {
        RedditProperties props = new RedditProperties();
        props.setAuthType(authType);
        props.setClientId("cid");
        props.setClientSecret("csecret");
        props.setUserAgent("java:test-app:v1.0");
        return props;
    }

    private static final class MutableClock extends Clock {
        private Instant instant;

        private MutableClock(Instant initial) {
            this.instant = initial;
        }

        void advanceSeconds(long seconds) {
            this.instant = this.instant.plusSeconds(seconds);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }
}
