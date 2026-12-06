package uga.group2.cs6370.services;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import uga.group2.cs6370.models.Media;
import uga.group2.cs6370.models.Tag;

@Service
public class RecommendationService {
    private record ScoredMedia(Media media, int score) {}

    private final FavoriteService favoriteService;
    private final MediaService mediaService;

    @Autowired
    public RecommendationService(FavoriteService favoriteService, MediaService mediaService) {
        this.favoriteService = favoriteService;
        this.mediaService = mediaService;
    }

    public List<Media> getRecommendations(int userID, Media.MediaType mediaType, int limit) throws SQLException {
        List<Media> recs = new ArrayList<Media>(); // return list


        List<Media> favorites = favoriteService.getFavorites(userID);
        if (favorites.isEmpty()) { // if the user has no favorites, return an empty list
            return recs; 
        }

        List<Integer> favoriteMediaIds = new ArrayList<>(); // used for filtering later

        HashMap<Integer, Integer> tagCountMap = new HashMap<>();

        for (Media favorite : favorites) {
            favoriteMediaIds.add(favorite.getMediaId()); // will use later for efficient filtering of candidates
            for (Tag tag : favorite.getTags()) {
                tagCountMap.put(tag.getTagId(), tagCountMap.getOrDefault(tag.getTagId(), 0) + 1);
            }
        }

        List<Media> candidates = mediaService.getMedia(5000, mediaType, null, "title"); // for the size of our current data pulls everyting into a list (not efficient for large datasets, but works for our current data size)

        List<ScoredMedia> scoredCandidates = new ArrayList<>();
        for (Media candidate : candidates) {
            if (favoriteMediaIds.contains(candidate.getMediaId())) {
                continue; // skip if the candidate is already a favorite
            }
            int score = 0;
            for (Tag tag : candidate.getTags()) {
                score += tagCountMap.getOrDefault(tag.getTagId(), 0);
            }
            if (score > 0) { // only add candidates that have a score greater than 0
                scoredCandidates.add(new ScoredMedia(candidate, score));
            }
        }

        scoredCandidates.sort((a, b) -> Integer.compare(b.score, a.score)); // sort by score desc

        for (int i = 0; i < Math.min(limit, scoredCandidates.size()); i++) {
            recs.add(scoredCandidates.get(i).media);
        }  
        return recs;

    }
}
