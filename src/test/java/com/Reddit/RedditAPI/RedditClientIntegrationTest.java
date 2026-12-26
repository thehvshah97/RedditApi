package com.Reddit.RedditAPI;

import java.util.Map;

import com.Reddit.RedditAPI.client.RedditClient;
import com.Reddit.RedditAPI.config.AuthType;
import com.Reddit.RedditAPI.dto.CommentRequest;
import com.Reddit.RedditAPI.dto.ComposeMessageRequest;
import com.Reddit.RedditAPI.dto.EditTextRequest;
import com.Reddit.RedditAPI.dto.ListingParams;
import com.Reddit.RedditAPI.dto.SearchParams;
import com.Reddit.RedditAPI.dto.SubmitPostRequest;
import com.Reddit.RedditAPI.dto.SubscribeRequest;
import com.Reddit.RedditAPI.dto.VoteRequest;
import com.Reddit.RedditAPI.exception.RedditApiException;
import com.fasterxml.jackson.databind.JsonNode;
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
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class RedditClientIntegrationTest {

    private static final String TOKEN_URL = "https://www.reddit.com/api/v1/access_token";

    @Test
    void standaloneBuilderCoversAllDomainsAndNormalizesTrailingSlash() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        RedditClient client = RedditClient.builder()
                .authType(AuthType.PASSWORD)
                .clientId("cid")
                .clientSecret("csecret")
                .username("alice")
                .password("pass")
                .userAgent("java:test-app:v1.0")
                .baseUrl("https://oauth.reddit.com///")
                .restClientBuilder(builder)
                .build();

        server.expect(requestTo(TOKEN_URL))
                .andRespond(withSuccess("""
                        {"access_token":"tok","token_type":"Bearer","expires_in":3600}
                        """, MediaType.APPLICATION_JSON));

        // Account
        server.expect(requestTo("https://oauth.reddit.com/api/v1/me"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer tok"))
                .andExpect(header(HttpHeaders.USER_AGENT, "java:test-app:v1.0"))
                .andRespond(withSuccess("""
                        {"name":"alice"}
                        """, MediaType.APPLICATION_JSON));

        server.expect(requestTo("https://oauth.reddit.com/api/v1/me/prefs"))
                .andExpect(method(HttpMethod.PATCH))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string(containsString("\"nightmode\":true")))
                .andRespond(withSuccess("""
                        {"nightmode":true}
                        """, MediaType.APPLICATION_JSON));

        // Links & Comments
        server.expect(requestTo("https://oauth.reddit.com/api/submit"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().string(containsString("api_type=json")))
                .andExpect(content().string(containsString("kind=link")))
                .andExpect(content().string(containsString("sr=java")))
                .andRespond(withSuccess("""
                        {"json":{"errors":[]}}
                        """, MediaType.APPLICATION_JSON));

        server.expect(requestTo("https://oauth.reddit.com/api/comment"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().string(containsString("thing_id=t3_abc")))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        server.expect(requestTo("https://oauth.reddit.com/api/editusertext"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        server.expect(requestTo("https://oauth.reddit.com/api/vote"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().string(containsString("dir=1")))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        // Subreddits
        server.expect(requestTo("https://oauth.reddit.com/r/java/about"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"data":{"display_name":"java"}}
                        """, MediaType.APPLICATION_JSON));

        server.expect(requestTo("https://oauth.reddit.com/api/subscribe"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().string(containsString("sr_name=java")))
                .andExpect(content().string(containsString("action=sub")))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        // Listings
        server.expect(requestTo("https://oauth.reddit.com/r/java/top?limit=5&t=week"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"kind":"Listing"}
                        """, MediaType.APPLICATION_JSON));

        // Search
        server.expect(requestTo("https://oauth.reddit.com/r/java/search?q=spring%20boot&sort=top&t=month&limit=10&restrict_sr=on"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"kind":"Listing"}
                        """, MediaType.APPLICATION_JSON));

        // Messages
        server.expect(requestTo("https://oauth.reddit.com/api/compose"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().string(containsString("to=bob")))
                .andRespond(withSuccess("""
                        {"json":{"errors":[]}}
                        """, MediaType.APPLICATION_JSON));

        JsonNode me = client.account().getMe();
        assertEquals("alice", me.get("name").asText());
        assertEquals(true, client.account().updatePrefs(Map.of("nightmode", true)).get("nightmode").asBoolean());
        client.linksAndComments().submit(new SubmitPostRequest("java", "Hello", "Link", "https://example.com", null, true, false, false));
        client.linksAndComments().comment(new CommentRequest("t3_abc", "Nice post!"));
        client.linksAndComments().editText(new EditTextRequest("t1_xyz", "Updated text"));
        client.linksAndComments().vote(new VoteRequest("t3_abc", 1));
        assertEquals("java", client.subreddits().getAbout("java").path("data").path("display_name").asText());
        client.subreddits().subscribe(new SubscribeRequest("java", "sub"));
        assertEquals("Listing", client.listings().getSubredditListing("java", "top", new ListingParams(5, null, null, "week")).get("kind").asText());
        assertEquals("Listing", client.search().searchInSubreddit("java", new SearchParams("spring boot", "top", "month", 10, null, null, null)).get("kind").asText());
        client.messages().compose(new ComposeMessageRequest("bob", "Hi", "Hello Bob"));

        server.verify();
    }

    @Test
    void retriesOnceOn401AfterRefreshingToken() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        RedditClient client = RedditClient.builder()
                .authType(AuthType.CLIENT_CREDENTIALS)
                .clientId("cid")
                .clientSecret("csecret")
                .userAgent("java:test-app:v1.0")
                .restClientBuilder(builder)
                .build();

        server.expect(requestTo(TOKEN_URL))
                .andRespond(withSuccess("""
                        {"access_token":"stale-tok","token_type":"Bearer","expires_in":3600}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo("https://oauth.reddit.com/hot?limit=25"))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer stale-tok"))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED));
        server.expect(requestTo(TOKEN_URL))
                .andRespond(withSuccess("""
                        {"access_token":"fresh-tok","token_type":"Bearer","expires_in":3600}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo("https://oauth.reddit.com/hot?limit=25"))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer fresh-tok"))
                .andRespond(withSuccess("""
                        {"kind":"Listing"}
                        """, MediaType.APPLICATION_JSON));

        JsonNode result = client.listings().getListing("hot", null);
        assertEquals("Listing", result.get("kind").asText());
        server.verify();
    }

    @Test
    void non2xxThrowsRedditApiException() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        RedditClient client = RedditClient.builder()
                .authType(AuthType.CLIENT_CREDENTIALS)
                .clientId("cid")
                .clientSecret("csecret")
                .userAgent("java:test-app:v1.0")
                .restClientBuilder(builder)
                .build();

        server.expect(requestTo(TOKEN_URL))
                .andRespond(withSuccess("""
                        {"access_token":"tok","token_type":"Bearer","expires_in":3600}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo("https://oauth.reddit.com/r/doesnotexist/about"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND).body("{\"error\":404}"));

        RedditApiException ex = assertThrows(RedditApiException.class, () -> client.subreddits().getAbout("doesnotexist"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        server.verify();
    }
}
