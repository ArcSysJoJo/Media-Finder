package uga.group2.cs6370.controllers;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public List<Media> getMedia(
            @RequestParam(defaultValue = "50") int limit,
            @RequestParam(required = false) Media.MediaType mediaType,
            @RequestParam(required = false) String tagName,
            @RequestParam(defaultValue = "title") String orderBy) throws SQLException {
        // mediaType = "movie", "TV", or "music"
        // sortBy = "title" or "releaseYear"
        return mediaService.getMedia(limit, mediaType, tagName, orderBy);
    }

    @GetMapping("/{type}/{id}")
    public ResponseEntity<Media> getMediaById(@PathVariable Media.MediaType type, @PathVariable int id) throws SQLException {
        Media media = mediaService.getMediaById(type, id);
        // Returns 404 not found if media does not exist
        return media == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(media);
    }

    @GetMapping("/{type}/{id}/similar")
    public ResponseEntity<List<Media>> getSimilarMedia(@PathVariable Media.MediaType type, @PathVariable int id) throws SQLException {
        List<Media> media = mediaService.getSimilarMedia(type, id);
        // Returns 404 not found if media does not exist
        return media == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(media);
    }
}
