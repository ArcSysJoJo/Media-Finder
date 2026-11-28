package uga.group2.cs6370.models;

public class MusicTrack extends Media {

    private final String artistName;
    private final String albumName;
    private final int durationSeconds;

    public MusicTrack(int mediaId, String title, String releaseYear, String imageURL,
                      String artistName, String albumName, int durationSeconds) {
        super(mediaId, MediaType.music, title, releaseYear, imageURL);
        this.artistName = artistName;
        this.albumName = albumName;
        this.durationSeconds = durationSeconds;
    }

    public String getArtistName() { return artistName; }

    public String getAlbumName() { return albumName; }

    public int getDurationSeconds() { return durationSeconds; }

}
