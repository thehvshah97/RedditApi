# RedditApi

A Java 17 / Spring Boot 3.2 wrapper for the [Reddit OAuth API](https://www.reddit.com/dev/api/) that can be used either as a **reusable Java client library** (`RedditClient`) or as a **Spring Boot REST service**.

## Features

- **All 3 OAuth2 flows** via `RedditTokenManager`:
  - `PASSWORD` — script app / personal account
  - `CLIENT_CREDENTIALS` — app-only / read-only access
  - `AUTHORIZATION_CODE` — authorize URL builder, code exchange, and refresh token flow
- **Thread-safe token caching** with a configurable expiry buffer (`reddit.token-expiry-buffer-seconds`) and automatic single retry on `401 Unauthorized`.
- **Dual usage**: standalone Java client (`RedditClient.builder()`) with no Spring Boot runtime required, plus auto-configured Spring beans via `RedditAutoConfiguration`.
- **Built on Spring `RestClient`** with base URL normalization, required `User-Agent` header injection, typed validated request DTOs, and centralized error handling (`GlobalExceptionHandler` / `RedditApiException`).

## Project Structure

```text
src/main/java/com/Reddit/RedditAPI/
├── RedditApiApplication.java        # Spring Boot entry point
├── auth/                            # OAuth token DTO & RedditTokenManager
├── client/                          # RedditClient facade, RedditHttpClient, and 6 domain clients
├── config/                          # AuthType, RedditProperties, RedditAutoConfiguration
├── controller/                      # REST controllers & GlobalExceptionHandler
├── dto/                             # Validated request records & query param helpers
└── exception/                       # RedditApiException (HTTP status + response body)
```

## Configuration

Set credentials with environment variables (never commit real secrets). You can also put overrides in an ignored `src/main/resources/application-local.properties` and run with `--spring.profiles.active=local`.

```bash
export REDDIT_AUTH_TYPE=PASSWORD           # PASSWORD | CLIENT_CREDENTIALS | AUTHORIZATION_CODE
export REDDIT_CLIENT_ID=your_client_id
export REDDIT_CLIENT_SECRET=your_client_secret
export REDDIT_USERNAME=your_reddit_username
export REDDIT_PASSWORD=your_reddit_password
export REDDIT_REDIRECT_URI=http://localhost:8080/auth/callback
export REDDIT_SCOPES=identity,read,submit,edit,save,vote,subscribe,mysubreddits,privatemessages,account
export REDDIT_USER_AGENT="java:my-app:v1.0 (by /u/your_reddit_username)"
```

For `AUTHORIZATION_CODE`:
- Optionally set `REDDIT_REFRESH_TOKEN`, **or**
- Call `GET /auth/authorize-url`, approve access in Reddit, and let Reddit redirect to `GET /auth/callback?code=...&state=...`.

## REST API Endpoints

A ready-to-import Postman v2.1 collection with sample payloads, query params, and collection variables is included at [postman/RedditApi.postman_collection.json](postman/RedditApi.postman_collection.json).

### Auth (`/auth`)
| Method | Path | Parameters | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/auth/authorize-url` | `state`, `permanent`, `scopes` (query, optional) | Builds the Reddit OAuth authorization URL |
| `GET` | `/auth/callback` | `code` (required), `state` (optional) | Exchanges auth code for tokens (returns sanitized metadata only) |
| `POST` | `/auth/token/refresh` | `refreshToken` (query, optional) | Refreshes the cached access token |

### Account (`/account`)
| Method | Path | Body / Params | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/account/me` | — | Current authenticated user profile |
| `GET` | `/account/karma` | — | Karma breakdown by subreddit |
| `GET` | `/account/trophies` | — | User trophies |
| `GET` | `/account/prefs` | — | User preferences |
| `PATCH` | `/account/prefs` | JSON object of preferences | Update user preferences |
| `GET` | `/account/friends` | — | Friends list |

### Links & Comments (`/api`)
| Method | Path | Body / Params | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/submit` | `{subreddit, title, kind, url/text, resubmit, nsfw, spoiler}` | Submit a `link` or `self` post |
| `POST` | `/api/comment` | `{thingId, text}` | Reply to a post or comment |
| `PATCH` | `/api/edit` | `{thingId, text}` | Edit a self post or comment |
| `DELETE` | `/api/things/{thingId}` | — | Delete a post or comment |
| `POST` | `/api/vote` | `{thingId, direction}` (`-1`, `0`, `1`) | Vote on a post or comment |
| `POST` | `/api/save` | `{id}`, optional `category` query param | Save a post or comment |
| `POST` | `/api/unsave` | `{id}` | Unsave a post or comment |
| `GET` | `/api/r/{subreddit}/comments/{articleId}` | `sort`, `limit`, `depth` (query, optional) | Fetch post and comments |

### Subreddits (`/subreddits`)
| Method | Path | Body / Params | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/subreddits/{subreddit}/about` | — | Subreddit metadata |
| `GET` | `/subreddits/mine/{where}` | `limit`, `after`, `before` (`subscriber`, `contributor`, `moderator`, `streams`) | Authenticated user's subreddits |
| `GET` | `/subreddits/search` | `q` (required), `limit`, `after` | Search subreddits |
| `POST` | `/subreddits/subscribe` | `{subreddit, action}` (`sub` or `unsub`) | Subscribe or unsubscribe |

### Listings (`/listings`)
| Method | Path | Parameters | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/listings/{sort}` | `limit`, `after`, `before`, `t` (`hot`, `new`, `top`, `rising`, `best`, `controversial`) | Front-page listing |
| `GET` | `/listings/r/{subreddit}/{sort}` | `limit`, `after`, `before`, `t` | Subreddit listing |

### Search (`/search`)
| Method | Path | Parameters | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/search` | `q` (required), `sort`, `t`, `limit`, `after`, `before`, `restrictSr` | Global post search |
| `GET` | `/search/r/{subreddit}` | `q` (required), `sort`, `t`, `limit`, `after`, `before`, `restrictSr` | Search within a subreddit |

### Messages (`/messages`)
| Method | Path | Body / Params | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/messages/{where}` | `limit`, `after`, `before` (`inbox`, `unread`, `sent`, `messages`, `comments`, `selfreply`, `mentions`) | Fetch messages |
| `POST` | `/messages/compose` | `{to, subject, text}` | Send a private message |
| `POST` | `/messages/read` | `{id}` | Mark a message as read |
| `POST` | `/messages/unread` | `{id}` | Mark a message as unread |

## Standalone Java Usage

```java
RedditClient reddit = RedditClient.builder()
        .authType(AuthType.PASSWORD)
        .clientId(System.getenv("REDDIT_CLIENT_ID"))
        .clientSecret(System.getenv("REDDIT_CLIENT_SECRET"))
        .username(System.getenv("REDDIT_USERNAME"))
        .password(System.getenv("REDDIT_PASSWORD"))
        .userAgent("java:my-app:v1.0 (by /u/my_username)")
        .build();

JsonNode me = reddit.account().getMe();
JsonNode hot = reddit.listings().getSubredditListing("java", "hot", new ListingParams(10, null, null, null));
JsonNode results = reddit.search().searchInSubreddit("java", new SearchParams("spring boot", "top", "month", 10, null, null, true));
```

## Running & Testing

Run the REST service with system Maven (`./mvnw` currently requires `.mvn/wrapper/maven-wrapper.properties`, which is not present in this repo):

```bash
mvn spring-boot:run
```

Run tests:

```bash
mvn test
```

## Repository Hygiene

The following should **not** be committed (all covered in [.gitignore](.gitignore)):
- Build outputs: `target/`, `bin/`, `*.class`, `*.jar`
- IDE metadata: `.classpath`, `.project`, `.settings/`, `.idea/`, `.vscode/`
- Local secrets & overrides: `.env`, `application-local.properties`
- OS & log files: `.DS_Store`, `*.log`

If `target/`, `bin/`, or Eclipse metadata files are already tracked in Git from earlier commits, `.gitignore` alone will not stop tracking them. Run:

```bash
git rm -r --cached target bin .classpath .project .settings
```

And if you no longer need the stale `bin/` directory on disk (it contains an older nested copy of this repository and compiled `.class` files), remove it manually with `rm -rf bin`.
