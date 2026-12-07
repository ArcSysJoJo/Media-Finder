package uga.group2.cs6370.services;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import uga.group2.cs6370.models.Media;
import uga.group2.cs6370.models.Tag;

@Service
public class RecommendationService {
    private record ScoredMedia(Media media, double score) {}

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

        Map<Integer, Double> tagScores = new HashMap<>();

        HashMap<Integer, Integer> candidateTagCountMap = new HashMap<>(); // used to normalize so rarer tags are worth more
        for (Media candidate : candidates) { // should not be ran every time in a productoin system but small enough for this project
            for (Tag tag : candidate.getTags()) {
                candidateTagCountMap.put(tag.getTagId(), candidateTagCountMap.getOrDefault(tag.getTagId(), 0) + 1);
            }
        }

        for (Media candidate : candidates) {
            if (favoriteMediaIds.contains(candidate.getMediaId())) {
                continue; // skip if the candidate is already a favorite
            }
            double score = 0;
            for (Tag tag : candidate.getTags()) {  
                double rarityWeight = 1.0 / Math.log(2 + candidateTagCountMap.getOrDefault(tag.getTagId(), 1)); // rarer tags are worth more
                score += rarityWeight * tagCountMap.getOrDefault(tag.getTagId(), 0); // weighted by how many of the user's favorites have this tag
            }
            if (!candidate.getTags().isEmpty()) {
                score /= Math.sqrt(candidate.getTags().size()); // normalize to avoid winning from volume
            }
            if (score > 0) { // only add candidates that have a score greater than 0
                tagScores.put(candidate.getMediaId(), score);
            }
        }

        Map<Integer, Double> cfScores = collaborativeScores(userID, new HashSet<>(favoriteMediaIds));


        double maxTagScore = tagScores.values().stream().max(Double::compare).orElse(1.0);
        double maxCfScore = cfScores.values().stream().max(Double::compare).orElse(1.0);

        for (Media candidate : candidates) {
            if (favoriteMediaIds.contains(candidate.getMediaId())) {
                continue; // skip if the candidate is already a favorite
            }
            double tagScore = tagScores.getOrDefault(candidate.getMediaId(), 0.0) / maxTagScore; // normalize to 0-1
            double cfScore = cfScores.getOrDefault(candidate.getMediaId(), 0.0) / maxCfScore; // normalize to 0-1
            double combinedScore = tagScore + cfScore; // both are 0-1, so they count equally
            if (combinedScore > 0) { // only add candidates that have a score greater than 0
                scoredCandidates.add(new ScoredMedia(candidate, combinedScore));
            }
        }

        scoredCandidates.sort((a, b) -> Double.compare(b.score, a.score)); // sort by score desc

        for (int i = 0; i < Math.min(limit, scoredCandidates.size()); i++) {
            recs.add(scoredCandidates.get(i).media);
        }  
        return recs;

    }

    private Map<Integer, Double> collaborativeScores(int userID, Set<Integer> currentFavorites) throws SQLException {
        Map<Integer, Set<Integer>> allFavs = favoriteService.getAllFavoriteIds();
        Map<Integer, Double> scores = new HashMap<>();

        for (Map.Entry<Integer, Set<Integer>> entry : allFavs.entrySet()) {
            int otherUserId = entry.getKey();
            Set<Integer> otherFavorites = entry.getValue();

            if (otherUserId == userID) {
                continue; // skip the current user
            }

            double similarity = jaccardSimilarity(currentFavorites, otherFavorites);
            if (similarity > 0) {
                for (Integer mediaId : otherFavorites) {
                    if (!currentFavorites.contains(mediaId)) { // only recommend media not already favorited
                        scores.put(mediaId, scores.getOrDefault(mediaId, 0.0) + similarity);
                    }
                }
            }
        }

        return scores;
    }

    private double jaccardSimilarity(Set<Integer> setA, Set<Integer> setB) {
        Set<Integer> intersection = new HashSet<>(setA);
        intersection.retainAll(setB);
        Set<Integer> union = new HashSet<>(setA);
        union.addAll(setB);
        return (double) intersection.size() / union.size();
    }

}
