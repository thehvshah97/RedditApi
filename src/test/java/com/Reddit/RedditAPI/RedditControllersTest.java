package com.Reddit.RedditAPI;

import com.Reddit.RedditAPI.client.RedditClient;
import com.Reddit.RedditAPI.config.AuthType;
import com.Reddit.RedditAPI.controller.AccountController;
import com.Reddit.RedditAPI.controller.AuthController;
import com.Reddit.RedditAPI.controller.GlobalExceptionHandler;
import com.Reddit.RedditAPI.controller.LinksAndCommentsController;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.RestClient;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RedditControllersTest {

    private static final String TOKEN_URL = "https://www.reddit.com/api/v1/access_token";

    @Test
    void accountEndpointsAreDistinctAndReturnJson() throws Exception {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        RedditClient client = createTestClient(builder, AuthType.CLIENT_CREDENTIALS);

        server.expect(requestTo(TOKEN_URL))
                .andRespond(withSuccess("""
                        {"access_token":"tok","token_type":"Bearer","expires_in":3600}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo("https://oauth.reddit.com/api/v1/me"))
                .andRespond(withSuccess("""
                        {"name":"alice"}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo("https://oauth.reddit.com/api/v1/me/karma"))
                .andRespond(withSuccess("""
                        {"kind":"KarmaList"}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo("https://oauth.reddit.com/api/v1/me/trophies"))
                .andRespond(withSuccess("""
                        {"kind":"TrophyList"}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo("https://oauth.reddit.com/api/v1/me/prefs"))
                .andRespond(withSuccess("""
                        {"nightmode":true}
                        """, MediaType.APPLICATION_JSON));

        MockMvc mvc = MockMvcBuilders.standaloneSetup(new AccountController(client.account()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mvc.perform(get("/account/me")).andExpect(status().isOk()).andExpect(jsonPath("$.name", is("alice")));
        mvc.perform(get("/account/karma")).andExpect(status().isOk()).andExpect(jsonPath("$.kind", is("KarmaList")));
        mvc.perform(get("/account/trophies")).andExpect(status().isOk()).andExpect(jsonPath("$.kind", is("TrophyList")));
        mvc.perform(get("/account/prefs")).andExpect(status().isOk()).andExpect(jsonPath("$.nightmode", is(true)));
        server.verify();
    }

    @Test
    void invalidSubmitRequestAndRedditErrorsReturnProperStatuses() throws Exception {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        RedditClient client = createTestClient(builder, AuthType.CLIENT_CREDENTIALS);

        server.expect(requestTo(TOKEN_URL))
                .andRespond(withSuccess("""
                        {"access_token":"tok","token_type":"Bearer","expires_in":3600}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo("https://oauth.reddit.com/api/submit"))
                .andRespond(withStatus(HttpStatus.FORBIDDEN).body("no access"));

        MockMvc mvc = MockMvcBuilders.standaloneSetup(new LinksAndCommentsController(client.linksAndComments()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        // Missing url for link post -> DTO compact constructor throws IllegalArgumentException -> 400
        mvc.perform(post("/api/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"subreddit":"java","title":"Test","kind":"link"}
                                """))
                .andExpect(status().isBadRequest());

        // Upstream 403 -> propagated as 403
        mvc.perform(post("/api/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"subreddit":"java","title":"Test","kind":"link","url":"https://example.com"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.details", is("no access")));
        server.verify();
    }

    @Test
    void authCallbackDoesNotLeakRawTokens() throws Exception {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        RedditClient client = createTestClient(builder, AuthType.AUTHORIZATION_CODE);

        server.expect(requestTo(TOKEN_URL))
                .andRespond(withSuccess("""
                        {"access_token":"secret-access","token_type":"bearer","expires_in":3600,"scope":"identity read","refresh_token":"secret-refresh"}
                        """, MediaType.APPLICATION_JSON));

        MockMvc mvc = MockMvcBuilders.standaloneSetup(new AuthController(client.auth()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mvc.perform(get("/auth/callback").param("code", "code123").param("state", "s1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated", is(true)))
                .andExpect(jsonPath("$.hasRefreshToken", is(true)))
                .andExpect(jsonPath("$.access_token").doesNotExist())
                .andExpect(jsonPath("$.refresh_token").doesNotExist());
        server.verify();
    }

    private static RedditClient createTestClient(RestClient.Builder builder, AuthType authType) {
        return RedditClient.builder()
                .authType(authType)
                .clientId("cid")
                .clientSecret("csecret")
                .redirectUri("http://localhost:8080/auth/callback")
                .userAgent("java:test-app:v1.0")
                .restClientBuilder(builder)
                .build();
    }
}
