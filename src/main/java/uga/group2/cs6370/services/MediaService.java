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

import uga.group2.cs6370.models.Media;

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
     * Returns up to `limit` media rows, ordered by title.
     */
    public List<Media> getMedia(int limit) throws SQLException {
        final String sql = """
            select mediaId, mediaType, title, releaseYear, imageURL
            from media
            order by title
            limit ?
        """;
        List<Media> media = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    media.add(new Media(
                        rs.getInt("mediaId"),
                        Media.MediaType.valueOf(rs.getString("mediaType")),
                        rs.getString("title"),
                        rs.getString("releaseYear"),
                        rs.getString("imageURL")));
                }
            }
        }
        return media;
    }
}
