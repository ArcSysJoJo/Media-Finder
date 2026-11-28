package uga.group2.cs6370.models;

public class Movie extends Media {

    private final String overview;
    private final int runtimeMinutes;
    private final String tmdbRating;

    public Movie(int mediaId, String title, String releaseYear, String imageURL,
                 String overview, int runtimeMinutes, String tmdbRating) {
        super(mediaId, MediaType.movie, title, releaseYear, imageURL);
        this.overview = overview;
        this.runtimeMinutes = runtimeMinutes;
        this.tmdbRating = tmdbRating;
    }

    public String getOverview() { return overview; }

    public int getRuntimeMinutes() { return runtimeMinutes; }

    public String getTmdbRating() { return tmdbRating; }

}
