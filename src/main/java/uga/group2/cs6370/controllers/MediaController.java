package uga.group2.cs6370.controllers;

import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import uga.group2.cs6370.models.Media;
import uga.group2.cs6370.services.MediaService;

/**
 * JSON API for media. GET /api/media?limit=50
 */
@RestController
@RequestMapping("/api/media")
public class MediaController {

    private final MediaService mediaService;

    @Autowired
    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @GetMapping
    public List<Media> getMedia(@RequestParam(defaultValue = "50") int limit) throws SQLException {
        return mediaService.getMedia(limit);
    }
}
