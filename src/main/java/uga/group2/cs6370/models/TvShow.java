package uga.group2.cs6370.models;

public class TvShow extends Media {

    private final String overview;
    private final int seasonCount;
    private final String tmdbRating;

    public TvShow(int mediaId, String title, String releaseYear, String imageURL,
                  String overview, int seasonCount, String tmdbRating) {
        super(mediaId, MediaType.TV, title, releaseYear, imageURL);
        this.overview = overview;
        this.seasonCount = seasonCount;
        this.tmdbRating = tmdbRating;
    }

    public String getOverview() { return overview; }

    public int getSeasonCount() { return seasonCount; }

    public String getTmdbRating() { return tmdbRating; }

}
