package uga.group2.cs6370.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import uga.group2.cs6370.models.Media;
import uga.group2.cs6370.models.Tag;

@Service
public class RecommendationService {
    private final DataSource dataSource;

    @Autowired
    public RecommendationService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Media> getRecommendations(int userID, Media.MediaType mediaType, int limit) throws SQLException {
        List<Media> recs = new ArrayList<>();

        List<Media> favorites = new FavoriteService(dataSource).getFavorites(userID);
        if (favorites.isEmpty()) {
            return recs; // No favorites, no recommendations
        }

        HashMap<Tag, Integer> tagCountMap = new HashMap<>();
        for (Media favorite : favorites) {
            List<Tag> favoriteTags = new TagService(dataSource).getTagsForMedia(favorite.getMediaId());
            for (Tag tag : favoriteTags) {
                tagCountMap.put(tag, tagCountMap.getOrDefault(tag, 0) + 1);
            }
        }

        return recs;
    }
}
