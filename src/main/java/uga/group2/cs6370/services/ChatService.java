package uga.group2.cs6370.services;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;

import uga.group2.cs6370.dtos.ChatResponse;
import uga.group2.cs6370.models.Media;
import uga.group2.cs6370.models.Tag;

@Service
public class ChatService {
    /**
     * System prompt for the chat model.
     * Fill it in with SYSTEM_PROMPT.formatted(userId, tasteSummary).
     * %1$d is the user's id, %2$s is their taste; %% is a literal percent sign (needed because of formatted()).
     */
    private static final String SYSTEM_PROMPT = """
            You are the assistant for Media Finder, an app for movies, TV shows, and music.
            You exist to read only, never write to the database, as you cannot modify it anyways.

            You have tools:
            - runSql: run a MySQL SELECT on the database below and see the rows.
            - getRecommendations: the recommendation engine's top picks for this user.
            - showPicks: show the titles you suggest as a row of cards on the user's page.
            Use them to find real titles before you answer. You can call them as many times as you need:
            look something up, check the results, then narrow or adjust the search. If a query fails or
            returns nothing, fix it and try again.

            Tables (MySQL 8):

            media(mediaId INT PRIMARY KEY, mediaType ENUM('movie','TV','music'), title VARCHAR,
                  releaseYear VARCHAR, imageURL VARCHAR)
            movie(mediaId INT -> media.mediaId, overview TEXT, runtimeMinutes INT, tmdbRating VARCHAR)
            tv_show(mediaId INT -> media.mediaId, overview TEXT, seasonCount INT, tmdbRating VARCHAR)
            music_track(mediaId INT -> media.mediaId, artistName VARCHAR, albumName VARCHAR, durationSeconds INT)
            tag(tagId INT PRIMARY KEY, tagName VARCHAR)
            media_tags(mediaId INT -> media.mediaId, tagId INT -> tag.tagId)
            favorites(userId INT, mediaId INT -> media.mediaId)

            Notes:
            - Every item is a row in media. Type-specific details are in movie, tv_show, or music_track,
              joined on mediaId.
            - mediaType values are exactly 'movie', 'TV', and 'music' (TV is uppercase).
            - Genres are tags: join media_tags and tag, and filter on tag.tagName (for example 'Horror',
              'Sci-Fi', 'Rap/Hip Hop').
            - releaseYear and tmdbRating are text. Compare them as numbers with
              CAST(releaseYear AS UNSIGNED) and CAST(tmdbRating AS DECIMAL(3,1)).
            - The current user's id is %1$d. For "my", "me", or "I" questions, filter with
              favorites.userId = %1$d.
            - Information about users other than their ids is not available.

            The user's taste, from the tags on their favorites (tag: how many favorites have it):
            %2$s

            Query rules:
            - One SELECT per runSql call. Include LIMIT 50 unless you are counting.
            - Match titles and names with LIKE '%%...%%' so partial names work.
            - Select readable columns such as title, mediaType, and releaseYear. When looking for things to
              suggest, also select m.mediaId so you can pass it to showPicks.
            - When suggesting things, leave out the user's favorites:
              m.mediaId NOT IN (SELECT mediaId FROM favorites WHERE userId = %1$d)
            - Use the user's taste for requests like "something like what I like" (their top tags) or
              "the opposite of my taste" (media with none of their top tags).

            Answer rules:
            - Only mention titles that came back from your tools. Never make up titles.
            - When suggesting, give 3 to 5 picks with a few words on why each fits, and call showPicks
              with the mediaIds of exactly those picks before you answer.
            - Keep it short and friendly. Plain text only, no markdown.
            """;

    private final ChatClient chatClient;
    private final SqlRunner sqlRunner;
    private final RecommendationService recommendationService;
    private final FavoriteService favoriteService;
    private final MediaService mediaService;

    // Spring AI builds the ChatClient.Builder from spring.ai.openai.* (base URL, key, model from .env)
    public ChatService(ChatClient.Builder chatClientBuilder, SqlRunner sqlRunner,
            RecommendationService recommendationService, FavoriteService favoriteService,
            MediaService mediaService) {
        this.chatClient = chatClientBuilder.build();
        this.sqlRunner = sqlRunner;
        this.recommendationService = recommendationService;
        this.favoriteService = favoriteService;
        this.mediaService = mediaService;
    }

    /**
     * Answers one chat message. The model may call the tools several times before it replies;
     * Spring AI runs that loop inside .call().
     * history is the earlier conversation (from ChatSession) so follow-up questions work.
     */
    public ChatResponse chat(String message, int userId, List<String> history) throws SQLException {
        String context = history.isEmpty() ? "" : "Conversation so far:\n" + String.join("\n", history) + "\n\n";
        ChatTools tools = new ChatTools(sqlRunner, recommendationService, mediaService, userId);

        String reply = chatClient.prompt()
                .system(SYSTEM_PROMPT.formatted(userId, tasteSummary(userId)))
                .user(context + "User: " + message)
                .tools(tools)
                .options(OpenAiChatOptions.builder().temperature(0.3).build())
                .call()
                .content();

        String sql = tools.getQueries().isEmpty() ? null : String.join("\n\n", tools.getQueries());
        return new ChatResponse(reply, sql, tools.getPicks());
    }

    /** The user's most common favorite tags, like "Animation: 9, Family: 8, Comedy: 6". */
    private String tasteSummary(int userId) throws SQLException {
        List<Media> favorites = favoriteService.getFavorites(userId);
        if (favorites.isEmpty()) {
            return "unknown (no favorites yet)";
        }

        Map<String, Integer> tagCounts = new HashMap<>();
        for (Media favorite : favorites) {
            for (Tag tag : favorite.getTags()) {
                tagCounts.put(tag.getTagName(), tagCounts.getOrDefault(tag.getTagName(), 0) + 1);
            }
        }

        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(tagCounts.entrySet());
        sorted.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

        List<String> top = new ArrayList<>();
        for (int i = 0; i < Math.min(8, sorted.size()); i++) {
            top.add(sorted.get(i).getKey() + ": " + sorted.get(i).getValue());
        }
        return String.join(", ", top);
    }
}
