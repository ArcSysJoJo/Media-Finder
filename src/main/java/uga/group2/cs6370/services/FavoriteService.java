package uga.group2.cs6370.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import uga.group2.cs6370.models.Media;
import uga.group2.cs6370.models.Tag;

@Service
public class FavoriteService {
    
    private final DataSource dataSource;


    @Autowired
    public FavoriteService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

   public boolean likeMedia(int userId, int mediaId) throws SQLException {
    //Inserts into  favorites table
    String sql = """
        INSERT INTO favorites (userId, mediaId)
        VALUES (?, ?)
        """;

    try (Connection conn = dataSource.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setInt(1, userId);
        pstmt.setInt(2, mediaId);

        return pstmt.executeUpdate() > 0;
    }
}

    public boolean unlikeMedia(int userId, int mediaId) throws SQLException {

        //Deletes from favorites table
        String sql = """
            DELETE FROM favorites
            WHERE userId = ?
            AND mediaId = ?
            """;

        try (Connection conn = dataSource.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, mediaId);

            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Media> getFavorites(int userId) throws SQLException {
        //Query getting all user's favorites along with accompanying tags
        String sql = 
        """
         SELECT
            m.mediaId,
            m.mediaType,
            m.title,
            m.releaseYear,
            m.imageURL,
            t.tagId,
            t.tagName
        FROM favorites f
        JOIN media m
            ON f.mediaId = m.mediaId
        LEFT JOIN media_tags mt
            ON m.mediaId = mt.mediaId
        LEFT JOIN tag t
            ON mt.tagId = t.tagId
        WHERE f.userId = ?
        ORDER BY m.title, t.tagName
        """;
        List<Media> FavList = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
 
            try (ResultSet rs = pstmt.executeQuery()) {
                int currentMediaId = 0;
                Media mediaToAdd = null; // Placeholder value
                while (rs.next()) { 
                    if (rs.getInt("mediaId") != currentMediaId) {
                        if (currentMediaId != 0) { // Add the Media to the list once we move to a new mediaId
                            FavList.add(mediaToAdd);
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
                    String tagName = rs.getString("tagName");
                    if (tagId > 0 && tagName != null) { // fix implemented because on left join tags can be null, so we have to avoid the behavior of addiing extra null tags
                        mediaToAdd.getTags().add(new Tag(tagId, tagName));
                    }
                }
                if (mediaToAdd != null) { // Add the last Media object to the list
                    FavList.add(mediaToAdd);
                }

            }
        }
        return FavList;
    }

    public Map<Integer, Set<Integer>> getAllFavoriteIds() throws SQLException {
        String sql = """
            SELECT userId, mediaId
            FROM favorites
            """;

            Map<Integer, Set<Integer>> userFavoritesMap = new HashMap<>();

        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                int userId = rs.getInt("userId");
                int mediaId = rs.getInt("mediaId");
                if (userFavoritesMap.containsKey(userId)) {
                    userFavoritesMap.get(userId).add(mediaId);
                } else {
                    Set<Integer> mediaIds = new HashSet<>();
                    mediaIds.add(mediaId);
                    userFavoritesMap.put(userId, mediaIds);
                }
            }
        }
        return userFavoritesMap;
    }
}
