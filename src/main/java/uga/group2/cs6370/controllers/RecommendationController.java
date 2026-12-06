package uga.group2.cs6370.controllers;

import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import uga.group2.cs6370.services.RecommendationService;
import uga.group2.cs6370.services.UserService;
import uga.group2.cs6370.models.Media;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController 
@RequestMapping("/api/recommendations")
public class RecommendationController {
    private final RecommendationService recommendationService;
    private final UserService userService;

    @Autowired 
    public RecommendationController(RecommendationService recommendationService, UserService userService) {
        this.recommendationService = recommendationService;
        this.userService = userService;
    }

    private int loggedInUserId() { // guranteed to be logged in since it is a call to /api/* which can never be null
        return userService.getLoggedInUser().getUserId();
    }

    @GetMapping()
    public List<Media> getRecommendations(
            @RequestParam(required = false) Media.MediaType mediaType,
            @RequestParam(defaultValue = "30") int limit) {
        try {
            return recommendationService.getRecommendations(loggedInUserId(), mediaType, limit);
        } catch (Exception e) {
            throw new RuntimeException("Error retrieving recommendations: " + e.getMessage());
        }
    }
}
