package uga.group2.cs6370.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the basic structure of any piece of media (Movie, TV, or Music) shown
 * in the application. Includes tags that are tied to the mediaId.
 * This class serves as a base for Movie, TvShow, and MusicTrack
 */
public class Media {

    public enum MediaType {
        movie, TV, music
    }
    
    private final int mediaId;
    private final MediaType mediaType;
    private final String title;
    private final String releaseYear;
    private final String imageURL;
    private final List<Tag> tags = new ArrayList<>();

    public Media(int mediaId, MediaType mediaType, String title, String releaseYear, String imageURL) {
        this.mediaId = mediaId;
        this.mediaType = mediaType;
        this.title = title;
        this.releaseYear = releaseYear;
        this.imageURL = imageURL;
    }

    public int getMediaId() { return mediaId; }

    public MediaType getMediaType() { return mediaType; }

    public String getTitle() { return title; }

    public String getReleaseYear() { return releaseYear; }

    public String getImageURL() { return imageURL; }

    public List<Tag> getTags() { return tags; }

}
