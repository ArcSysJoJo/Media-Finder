package uga.group2.cs6370.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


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
}
