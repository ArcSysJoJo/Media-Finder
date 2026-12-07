package uga.group2.cs6370.services;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import uga.group2.cs6370.models.Media;

/**
 * The tools the chat model can call while answering one message. Spring AI runs the loop:
 * the model calls a tool, gets the result back, and can call more tools before it answers.
 *
 * A new ChatTools is made for every message (not a Spring bean), so the user id is fixed
 * by our code and the model can't ask for someone else's recommendations.
 */
public class ChatTools {
    private static final int MAX_TOOL_CALLS = 8; // stops a confused model from looping forever

    private final SqlRunner sqlRunner;
    private final RecommendationService recommendationService;
    private final MediaService mediaService;
    private final int userId;

    private final List<String> queries = new ArrayList<>(); // every SQL query the model ran, for the response
    private List<Integer> pickIds = List.of();              // what the model chose to show in the row
    private int toolCalls = 0;

    public ChatTools(SqlRunner sqlRunner, RecommendationService recommendationService,
            MediaService mediaService, int userId) {
        this.sqlRunner = sqlRunner;
        this.recommendationService = recommendationService;
        this.mediaService = mediaService;
        this.userId = userId;
    }

    @Tool(description = """
            Run one read-only MySQL SELECT query on the media database and get the rows back.
            If the query fails you get the error message, so you can fix the query and try again.""")
    public String runSql(@ToolParam(description = "One MySQL SELECT statement") String query) {
        if (++toolCalls > MAX_TOOL_CALLS) {
            return "Tool limit reached. Answer with what you have found so far.";
        }
        queries.add(query);
        System.out.println("Chat tool runSql: " + query.replace('\n', ' '));
        try {
            List<Map<String, Object>> rows = sqlRunner.run(query);
            return rows.isEmpty() ? "The query returned no rows." : rows.toString();
        } catch (SQLException e) {
            System.out.println("  failed: " + e.getMessage());
            return "The query failed: " + e.getMessage();
        }
    }

    @Tool(description = """
            Get the recommendation engine's top picks for the current user. The engine scores media by
            the tags of the user's favorites and by what users with similar favorites liked.""")
    public String getRecommendations(
            @ToolParam(description = "'movie', 'TV', or 'music' for one type, or 'all'") String mediaType) {
        if (++toolCalls > MAX_TOOL_CALLS) {
            return "Tool limit reached. Answer with what you have found so far.";
        }
        System.out.println("Chat tool getRecommendations: " + mediaType);

        Media.MediaType type = null; // null means all types
        for (Media.MediaType t : Media.MediaType.values()) {
            if (t.name().equalsIgnoreCase(mediaType)) {
                type = t;
            }
        }

        try {
            List<Media> recs = recommendationService.getRecommendations(userId, type, 15);
            if (recs.isEmpty()) {
                return "No recommendations: the user has no favorites yet.";
            }
            StringBuilder text = new StringBuilder();
            for (Media media : recs) {
                text.append("- mediaId ").append(media.getMediaId()).append(": ").append(media.getTitle())
                        .append(" (").append(media.getMediaType()).append(", ").append(media.getReleaseYear()).append(")\n");
            }
            return text.toString();
        } catch (SQLException e) {
            return "Could not load recommendations: " + e.getMessage();
        }
    }

    @Tool(description = """
            Show the titles you are suggesting as a row of cards on the user's page. Call this once with the
            mediaIds of the titles you mention in your answer, best first. Only for suggestions, not for
            plain lookups like counts.""")
    public String showPicks(@ToolParam(description = "mediaIds of your picks, best first") List<Integer> mediaIds) {
        // Not counted toward the tool limit, so the model can always show what it found.
        System.out.println("Chat tool showPicks: " + mediaIds);
        pickIds = mediaIds.stream().distinct().limit(12).toList();
        return "Shown " + pickIds.size() + " picks on the page.";
    }

    public List<String> getQueries() {
        return queries;
    }

    /** The picked media with posters and tags, in the model's order. */
    public List<Media> getPicks() throws SQLException {
        if (pickIds.isEmpty()) {
            return List.of();
        }
        // Small catalog, so load it all and pick out the ids (same approach as the recommendations).
        Map<Integer, Media> byId = new HashMap<>();
        for (Media media : mediaService.getMedia(5000, null, null, "title")) {
            byId.put(media.getMediaId(), media);
        }
        List<Media> picks = new ArrayList<>();
        for (int id : pickIds) {
            if (byId.containsKey(id)) { // skip ids the model made up
                picks.add(byId.get(id));
            }
        }
        return picks;
    }
}
