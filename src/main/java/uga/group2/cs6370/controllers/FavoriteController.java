package uga.group2.cs6370.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;


import uga.group2.cs6370.services.FavoriteService;
import uga.group2.cs6370.services.UserService;

import uga.group2.cs6370.models.Media;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    

    private final FavoriteService favoriteService;
    private final UserService userService;

    @Autowired
    public FavoriteController(FavoriteService favoriteService, UserService userService) {
        this.favoriteService = favoriteService;
        this.userService = userService;
    }

    private int loggedInUserId() { // guranteed to be logged in since it is a call to /api/* which can never be null
        return userService.getLoggedInUser().getUserId();
    }

    /*
    * This handles the /favorites GET request to populate the favorites list for a user
    */
    @GetMapping
    public List<Media> getFavorites() {
        try {
            return favoriteService.getFavorites(loggedInUserId());
        } catch (Exception e) {
            throw new RuntimeException("Error retrieving favorites: " + e.getMessage());
        }
    }

     @PostMapping("/{mediaId}")
    public ResponseEntity<Boolean> likeMedia(
            @PathVariable int mediaId) {
        try {
            boolean added = favoriteService.likeMedia(
                loggedInUserId(), mediaId);

            return ResponseEntity.ok(added);
        } catch (Exception e) {
            throw new RuntimeException(
                "Error adding favorite: " + e.getMessage(), e);
        }
    }

     @DeleteMapping("/{mediaId}")
    public ResponseEntity<Boolean> unlikeMedia(
            @PathVariable int mediaId) {
        try {
            boolean removed = favoriteService.unlikeMedia(
                loggedInUserId(), mediaId);

            return ResponseEntity.ok(removed);
        } catch (Exception e) {
            throw new RuntimeException(
                "Error removing favorite: " + e.getMessage(), e);
        }
    }
}
