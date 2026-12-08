package uga.group2.cs6370.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import uga.group2.cs6370.models.*;

/**
 * Media related queries.
 */
@Service
public class MediaService {

    private final DataSource dataSource;

    @Autowired
    public MediaService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Returns up to `limit` media rows, ordered by either title or releaseYear.
     * Also optionally filtered by mediaType and/or tagName
     * Includes a list of Tags for each Media object
     */
    public List<Media> getMedia(int limit, Media.MediaType mediaType, String tagName, String sortBy) throws SQLException {
        // Create dynamic WHERE clauses based on if mediaType and/or tagName filters are applied or not
        String mediaTypeWhereClause = "";
        String tagNameWhereClause = "";
        if (mediaType != null) {
            mediaTypeWhereClause = "mediaType = ?";
        }
        if (tagName != null) { // Subquery checks if the Media contains the tagName
            tagNameWhereClause = """
                ? in
                    (select T.tagName
                    from media_tags MT
                    left join tag T
                        on MT.tagId = T.tagId
                    where MT.mediaId = media.mediaId)
            """;
        }
        String totalWhereClause = "";
        if (mediaType != null ^ tagName != null) { // Only true if one of the filters are null
            totalWhereClause = "where " + mediaTypeWhereClause + tagNameWhereClause;
        } else if (mediaType != null && tagName != null) {
            totalWhereClause = "where " + mediaTypeWhereClause + " and " + tagNameWhereClause;
        }

        /* Prepared statement can't be used to name attribute names, so we need to make a whitelist
           for valid ORDER BY statements to prevent SQL injections */
        String orderByClause = "";
        if ("releaseYear".equals(sortBy)) {
            orderByClause = "order by releaseYear desc";
        } else {
            orderByClause = "order by title";
        }

        // Insert WHERE clauses into query using .formatted()
        final String sql = """
            with M as (
                select mediaId, mediaType, title, releaseYear, imageURL
                from media
                %s
                %s
                limit ?
            )
            select M.mediaId, M.mediaType, M.title, M.releaseYear, M.imageURL, T.tagId, T.tagName
            from M
            left join media_tags MT
                on M.mediaId = MT.mediaId
            left join tag T
                on MT.tagId = T.tagId
        """.formatted(totalWhereClause, orderByClause);

        List<Media> mediaList = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (mediaType != null && tagName == null) { // Only tag filter applied
                pstmt.setString(1, mediaType.name());
                pstmt.setInt(2, limit);
            } else if (mediaType == null && tagName != null) { // Only media type filter applied
                pstmt.setString(1, tagName);
                pstmt.setInt(2, limit);
            } else if (mediaType != null && tagName != null) { // Both filters applied
                pstmt.setString(1, mediaType.name());
                pstmt.setString(2, tagName);
                pstmt.setInt(3, limit);
            } else { // No filter applied
                pstmt.setInt(1, limit);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                int currentMediaId = 0;
                Media mediaToAdd = null; // Placeholder value
                while (rs.next()) {
                    if (rs.getInt("mediaId") != currentMediaId) {
                        if (currentMediaId != 0) { // Add the Media to the list once we move to a new mediaId
                            mediaList.add(mediaToAdd);
                        }
                        currentMediaId = rs.getInt("mediaId");
                        mediaToAdd = new Media(
                            rs.getInt("mediaId"),
                            Media.MediaType.valueOf(rs.getString("mediaType")),
                            rs.getString("title"),
                            rs.getString("releaseYear"),
                            rs.getString("imageURL"));
                    }
                    int tagId = rs.getInt("tagId");
                    if (!rs.wasNull()) { // left join gives a null tag row for media with no tags
                        mediaToAdd.getTags().add(new Tag(tagId, rs.getString("tagName")));
                    }
                }
                if (mediaToAdd != null) { // Add the last Media object to the list
                    mediaList.add(mediaToAdd);
                }

            }
        }
        return mediaList;
    }

    public Media getMediaById(Media.MediaType type, int id) throws SQLException {
        // Match type to database table name
        String table = switch (type) {
            case movie -> "movie";
            case TV -> "tv_show";
            case music -> "music_track";
        };

        final String sql = """
                select *
                from media M
                join %s X on M.mediaid = X.mediaid
                left join media_tags MT
                    on M.mediaId = MT.mediaId
                left join tag T
                    on MT.tagId = T.tagId
                where M.mediaid = ?
                """.formatted(table);

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                Media media = null;
                while (rs.next()) {
                    if (media == null) {
                        media = mapRow(type, rs);
                    }
                    int tagId = rs.getInt("tagId");
                    if (!rs.wasNull()) {          // in case of no tags through left join
                        media.getTags().add(new Tag(tagId, rs.getString("tagName")));
                    }
                }
                return media;
            }
        }
    }

    private static Media mapRow(Media.MediaType type, ResultSet rs) throws SQLException {
        int id = rs.getInt("mediaId");
        String title = rs.getString("title");
        String year = rs.getString("releaseYear");
        String img = rs.getString("imageURL");

        return switch (type) {
            case movie -> new Movie(id, title, year, img,
                    rs.getString("overview"), rs.getInt("runtimeMinutes"), rs.getString("tmdbRating"));
            case TV -> new TvShow(id, title, year, img,
                    rs.getString("overview"), rs.getInt("seasonCount"), rs.getString("tmdbRating"));
            case music -> new MusicTrack(id, title, year, img,
                    rs.getString("artistName"), rs.getString("albumName"), rs.getInt("durationSeconds"));
        };
    }

    public List<Media> getSimilarMedia(Media.MediaType type, int id) throws SQLException {
        final String sql = """
            with similar as (
                select M.mediaId, M.mediaType, M.title, M.releaseYear, M.imageURL,
                       count(*) as sharedTags
                from media_tags MT1
                join media_tags MT2
                    on MT1.tagId = MT2.tagId
                   and MT2.mediaId != MT1.mediaId
                join media M
                    on M.mediaId = MT2.mediaId
                where MT1.mediaId = ?
                  and M.mediaType = ?                  -- same type only (optional)
                group by M.mediaId, M.mediaType, M.title, M.releaseYear, M.imageURL
                order by sharedTags desc, M.title
                limit ?
            )
            select S.*, T.tagId, T.tagName
            from similar S
            left join media_tags MT on S.mediaId = MT.mediaId
            left join tag T on MT.tagId = T.tagId
            order by S.sharedTags desc, S.title, S.mediaId
            """;

        List<Media> mediaList = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.setString(2, type.name());
            pstmt.setInt(3, 10);

            try (ResultSet rs = pstmt.executeQuery()) {
                int currentMediaId = 0;
                Media mediaToAdd = null; // Placeholder value
                while (rs.next()) {
                    if (rs.getInt("mediaId") != currentMediaId) {
                        if (currentMediaId != 0) { // Add the Media to the list once we move to a new mediaId
                            mediaList.add(mediaToAdd);
                        }
                        currentMediaId = rs.getInt("mediaId");
                        mediaToAdd = new Media(
                                rs.getInt("mediaId"),
                                Media.MediaType.valueOf(rs.getString("mediaType")),
                                rs.getString("title"),
                                rs.getString("releaseYear"),
                                rs.getString("imageURL"));
                    }
                    mediaToAdd.getTags().add(new Tag(
                            rs.getInt("tagId"),
                            rs.getString("tagName")
                    ));
                }
                if (mediaToAdd != null) { // Add the last Media object to the list
                    mediaList.add(mediaToAdd);
                }
            }
        }
        return mediaList;
    }
}
