package uga.group2.cs6370.dtos;

import java.util.List;

import uga.group2.cs6370.models.Media;

// sql is the queries the bot ran (or null); picks is the media it chose to show in the row (or empty)
public record ChatResponse(String reply, String sql, List<Media> picks) {}
