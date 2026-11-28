package uga.group2.cs6370.models;

/**
 * A row from the media table.
 */
public class Media {
    private final int mediaId;
    private final String mediaType;
    private final String title;
    private final String releaseYear;

    public Media(int mediaId, String mediaType, String title, String releaseYear) {
        this.mediaId = mediaId;
        this.mediaType = mediaType;
        this.title = title;
        this.releaseYear = releaseYear;
    }

    public int getMediaId() { return mediaId; }
    public String getMediaType() { return mediaType; }
    public String getTitle() { return title; }
    public String getReleaseYear() { return releaseYear; }
}
