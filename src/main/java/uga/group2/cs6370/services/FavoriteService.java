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


@Service
public class FavoriteService {
    
    private final DataSource dataSource;


    @Autowired
    public FavoriteService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Media> getFavorites(int userId) throws SQLException {
        List<Media> favorites = new ArrayList<>();
        String sql = "SELECT m.* from media m join favorites f on m.mediaId = f.mediaId where f.userId = ? ORDER BY m.title";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
 
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Media media = new Media(
                        rs.getInt("mediaID"),
                        Media.MediaType.valueOf(rs.getString("mediaType")),
                        rs.getString("title"),
                        rs.getString("releaseYear"),
                        rs.getString("imageURL")
                    );
                    favorites.add(media);
                }
            }
        }
        return favorites;
    }
}
