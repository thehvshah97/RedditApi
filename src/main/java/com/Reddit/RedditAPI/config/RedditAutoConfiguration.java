package com.Reddit.RedditAPI.config;

import com.Reddit.RedditAPI.auth.RedditTokenManager;
import com.Reddit.RedditAPI.client.AccountClient;
import com.Reddit.RedditAPI.client.LinksAndCommentsClient;
import com.Reddit.RedditAPI.client.ListingsClient;
import com.Reddit.RedditAPI.client.MessagesClient;
import com.Reddit.RedditAPI.client.RedditClient;
import com.Reddit.RedditAPI.client.RedditHttpClient;
import com.Reddit.RedditAPI.client.SearchClient;
import com.Reddit.RedditAPI.client.SubredditClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(RedditProperties.class)
public class RedditAutoConfiguration {

    @Bean
    public RedditTokenManager redditTokenManager(RedditProperties properties, RestClient.Builder restClientBuilder) {
        return new RedditTokenManager(properties, restClientBuilder);
    }

    @Bean
    public RedditHttpClient redditHttpClient(
            RedditProperties properties,
            RedditTokenManager tokenManager,
            RestClient.Builder restClientBuilder
    ) {
        return new RedditHttpClient(properties, tokenManager, restClientBuilder);
    }

    @Bean
    public AccountClient accountClient(RedditHttpClient httpClient) {
        return new AccountClient(httpClient);
    }

    @Bean
    public LinksAndCommentsClient linksAndCommentsClient(RedditHttpClient httpClient) {
        return new LinksAndCommentsClient(httpClient);
    }

    @Bean
    public SubredditClient subredditClient(RedditHttpClient httpClient) {
        return new SubredditClient(httpClient);
    }

    @Bean
    public ListingsClient listingsClient(RedditHttpClient httpClient) {
        return new ListingsClient(httpClient);
    }

    @Bean
    public SearchClient searchClient(RedditHttpClient httpClient) {
        return new SearchClient(httpClient);
    }

    @Bean
    public MessagesClient messagesClient(RedditHttpClient httpClient) {
        return new MessagesClient(httpClient);
    }

    @Bean
    public RedditClient redditClient(
            RedditTokenManager tokenManager,
            AccountClient accountClient,
            LinksAndCommentsClient linksAndCommentsClient,
            SubredditClient subredditClient,
            ListingsClient listingsClient,
            SearchClient searchClient,
            MessagesClient messagesClient
    ) {
        return new RedditClient(
                tokenManager,
                accountClient,
                linksAndCommentsClient,
                subredditClient,
                listingsClient,
                searchClient,
                messagesClient
        );
    }
}
