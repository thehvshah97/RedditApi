package com.Reddit.RedditAPI.client;

import java.time.Clock;

import com.Reddit.RedditAPI.auth.RedditTokenManager;
import com.Reddit.RedditAPI.config.AuthType;
import com.Reddit.RedditAPI.config.RedditProperties;
import org.springframework.web.client.RestClient;

/**
 * Facade for using the Reddit API wrapper either as a Spring bean or directly in standalone Java code.
 */
public class RedditClient {

    private final RedditTokenManager tokenManager;
    private final AccountClient account;
    private final LinksAndCommentsClient linksAndComments;
    private final SubredditClient subreddits;
    private final ListingsClient listings;
    private final SearchClient search;
    private final MessagesClient messages;

    public RedditClient(
            RedditTokenManager tokenManager,
            AccountClient account,
            LinksAndCommentsClient linksAndComments,
            SubredditClient subreddits,
            ListingsClient listings,
            SearchClient search,
            MessagesClient messages
    ) {
        this.tokenManager = tokenManager;
        this.account = account;
        this.linksAndComments = linksAndComments;
        this.subreddits = subreddits;
        this.listings = listings;
        this.search = search;
        this.messages = messages;
    }

    public static Builder builder() {
        return new Builder();
    }

    public RedditTokenManager auth() {
        return tokenManager;
    }

    public AccountClient account() {
        return account;
    }

    public LinksAndCommentsClient linksAndComments() {
        return linksAndComments;
    }

    public SubredditClient subreddits() {
        return subreddits;
    }

    public ListingsClient listings() {
        return listings;
    }

    public SearchClient search() {
        return search;
    }

    public MessagesClient messages() {
        return messages;
    }

    public static final class Builder {
        private final RedditProperties properties = new RedditProperties();
        private RestClient.Builder restClientBuilder = RestClient.builder();
        private Clock clock = Clock.systemUTC();

        private Builder() {
        }

        public Builder authType(AuthType authType) {
            properties.setAuthType(authType);
            return this;
        }

        public Builder clientId(String clientId) {
            properties.setClientId(clientId);
            return this;
        }

        public Builder clientSecret(String clientSecret) {
            properties.setClientSecret(clientSecret);
            return this;
        }

        public Builder username(String username) {
            properties.setUsername(username);
            return this;
        }

        public Builder password(String password) {
            properties.setPassword(password);
            return this;
        }

        public Builder redirectUri(String redirectUri) {
            properties.setRedirectUri(redirectUri);
            return this;
        }

        public Builder refreshToken(String refreshToken) {
            properties.setRefreshToken(refreshToken);
            return this;
        }

        public Builder scopes(String scopes) {
            properties.setScopes(scopes);
            return this;
        }

        public Builder userAgent(String userAgent) {
            properties.setUserAgent(userAgent);
            return this;
        }

        public Builder baseUrl(String baseUrl) {
            properties.setBaseUrl(baseUrl);
            return this;
        }

        public Builder accessTokenUrl(String accessTokenUrl) {
            properties.setAccessTokenUrl(accessTokenUrl);
            return this;
        }

        public Builder authorizeUrl(String authorizeUrl) {
            properties.setAuthorizeUrl(authorizeUrl);
            return this;
        }

        public Builder tokenExpiryBufferSeconds(long seconds) {
            properties.setTokenExpiryBufferSeconds(seconds);
            return this;
        }

        public Builder restClientBuilder(RestClient.Builder restClientBuilder) {
            this.restClientBuilder = restClientBuilder;
            return this;
        }

        public Builder clock(Clock clock) {
            this.clock = clock;
            return this;
        }

        public RedditClient build() {
            RedditTokenManager tokenManager = new RedditTokenManager(properties, restClientBuilder, clock);
            RedditHttpClient httpClient = new RedditHttpClient(properties, tokenManager, restClientBuilder);
            return new RedditClient(
                    tokenManager,
                    new AccountClient(httpClient),
                    new LinksAndCommentsClient(httpClient),
                    new SubredditClient(httpClient),
                    new ListingsClient(httpClient),
                    new SearchClient(httpClient),
                    new MessagesClient(httpClient)
            );
        }
    }
}
