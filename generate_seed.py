import requests
import time

TMDB_API_KEY = "9b5adea177b1c6533cfefa2170995767"
TMDB_IMAGE_BASE = "https://image.tmdb.org/t/p/w500"
OUTPUT_FILE = "data.sql"

# Tracks auto-increment IDs in Python so foreign keys align cleanly
media_id_counter = 1
tag_map = {}  # tagName (lowercase) -> tagId
tag_id_counter = 1

sql_lines = [
    "USE media_finder;",
    "SET FOREIGN_KEY_CHECKS = 0;",
    ""
]

def escape_sql(val):
    if val is None:
        return ""
    return str(val).replace("\\", "\\\\").replace("'", "''").replace("\n", " ").replace("\r", "")

def get_or_create_tag(tag_name):
    global tag_id_counter
    clean_name = tag_name.strip()
    key = clean_name.lower()
    if not key:
        return None
    if key not in tag_map:
        tag_map[key] = tag_id_counter
        sql_lines.append(f"INSERT INTO tag (tagId, tagName) VALUES ({tag_id_counter}, '{escape_sql(clean_name)}');")
        tag_id_counter += 1
    return tag_map[key]

def link_media_tags(media_id, tag_names):
    seen_tags = set()
    for name in tag_names:
        t_id = get_or_create_tag(name)
        if t_id and t_id not in seen_tags:
            seen_tags.add(t_id)
            sql_lines.append(f"INSERT INTO media_tags (mediaId, tagId) VALUES ({media_id}, {t_id});")

def normalize_genres(raw_genres):
    genres = []
    for g in raw_genres:
        # Split compound genres like "Sci-Fi & Fantasy" so tags match across media!
        for part in g["name"].split("&"):
            clean_genre = part.strip()
            if clean_genre == "Science Fiction": # Needed because for some reason, TMDB labels movies as "Science Fiction" and TV as "Sci-Fi"
                clean_genre = "Sci-Fi"
            genres.append(clean_genre)
    return genres

# ==========================================
# 1. FETCH MOVIES FROM TMDB (~400 rows)
# ==========================================
print("Fetching Movies from TMDB...")
for page in range(1, 21):  # 20 pages * 20 = 400 movies
    res = requests.get(
        "https://api.themoviedb.org/3/movie/popular",
        params={"api_key": TMDB_API_KEY, "page": page}
    ).json()
    
    for item in res.get("results", []):
        tmdb_id = item["id"]
        # Fetch full details to get runtimeMinutes and genre names
        details = requests.get(
            f"https://api.themoviedb.org/3/movie/{tmdb_id}",
            params={"api_key": TMDB_API_KEY}
        ).json()
        
        title = escape_sql(details.get("title", "Unknown Title"))[:255]
        release_date = details.get("release_date") or "0000"
        release_year = escape_sql(release_date[:4])
        overview = escape_sql(details.get("overview") or "No overview available.")
        runtime = details.get("runtime") or 0
        rating = escape_sql(round(details.get("vote_average", 0.0), 1))
        genres = normalize_genres(details.get("genres", []))

        poster_path = details.get("poster_path")
        image_url = f"'{escape_sql(TMDB_IMAGE_BASE + poster_path)}'" if poster_path else "NULL"
        
        m_id = media_id_counter
        media_id_counter += 1
        
        sql_lines.append(
            f"INSERT INTO media (mediaId, mediaType, title, releaseYear, imageURL) "
            f"VALUES ({m_id}, 'movie', '{title}', '{release_year}', {image_url});"
        )
        sql_lines.append(
            f"INSERT INTO movie (mediaId, overview, runtimeMinutes, tmdbRating) "
            f"VALUES ({m_id}, '{overview}', {runtime}, '{rating}');"
        )
        link_media_tags(m_id, genres)
    time.sleep(0.1)

# ==========================================
# 2. FETCH TV SHOWS FROM TMDB (~400 rows)
# ==========================================
print("Fetching TV Shows from TMDB...")
for page in range(1, 21):  # 20 pages * 20 = 400 TV shows
    res = requests.get(
        "https://api.themoviedb.org/3/tv/popular",
        params={"api_key": TMDB_API_KEY, "page": page}
    ).json()
    
    for item in res.get("results", []):
        tmdb_id = item["id"]
        # Fetch full details to get seasonCount and genre names
        details = requests.get(
            f"https://api.themoviedb.org/3/tv/{tmdb_id}",
            params={"api_key": TMDB_API_KEY}
        ).json()
        
        title = escape_sql(details.get("name", "Unknown Show"))[:255]
        first_air = details.get("first_air_date") or "0000"
        release_year = escape_sql(first_air[:4])
        overview = escape_sql(details.get("overview") or "No overview available.")
        seasons = details.get("number_of_seasons") or 1
        rating = escape_sql(round(details.get("vote_average", 0.0), 1))
        # Normalize TMDB TV genre names so they overlap nicely with Movie/Music tags
        genres = normalize_genres(details.get("genres", []))

        poster_path = details.get("poster_path")
        image_url = f"'{escape_sql(TMDB_IMAGE_BASE + poster_path)}'" if poster_path else "NULL"
                
        m_id = media_id_counter
        media_id_counter += 1
        
        sql_lines.append(
            f"INSERT INTO media (mediaId, mediaType, title, releaseYear, imageURL) "
            f"VALUES ({m_id}, 'TV', '{title}', '{release_year}', {image_url});"
        )
        sql_lines.append(
            f"INSERT INTO tv_show (mediaId, overview, seasonCount, tmdbRating) "
            f"VALUES ({m_id}, '{overview}', {seasons}, '{rating}');"
        )
        link_media_tags(m_id, genres)
    time.sleep(0.1)

# ==========================================
# 3. FETCH MUSIC TRACKS FROM DEEZER (~450 rows)
# ==========================================
print("Fetching Music Tracks from Deezer...")
# Map Deezer Genre Name -> Cross-Media Tag so music connects to Movies & TV
deezer_genre_to_cross_tag = {
    "Pop": ["Comedy", "Romance"],
    "Rock": ["Action", "Adventure"],
    "Films/Games": ["Drama", "Fantasy"],
    "Jazz": ["Mystery", "Romance"],
    "Electro": ["Sci-Fi", "Thriller"],
    "Rap/Hip Hop": ["Crime", "Action"],
    "Classical": ["History", "Drama"],
    "Alternative": ["Drama", "Mystery"],
    "Metal": ["Horror", "Thriller"],
    "R&B": ["Romance", "Drama"],
    "Folk": ["Adventure", "Family"],
    "Reggae": ["Comedy", "Adventure"]
}

seen_deezer_ids = set()

album_year_cache = {}  # album_id -> "YYYY"

def get_album_release_year(album_id):
    if not album_id:
        return "0000"
    if album_id in album_year_cache:
        return album_year_cache[album_id]
    
    try:
        album_res = requests.get(f"https://api.deezer.com/album/{album_id}").json()
        r_date = album_res.get("release_date") or "0000"
        year = str(r_date)[:4]
    except Exception:
        year = "0000"
        
    album_year_cache[album_id] = year
    time.sleep(0.05)  # Gentle pause to respect Deezer's rate limit (50 req / 5 sec)
    return year

# Step 1: Fetch official Deezer genres
genres_res = requests.get("https://api.deezer.com/genre").json()

for genre_obj in genres_res.get("data", []):
    g_name = genre_obj.get("name")
    g_id = genre_obj.get("id")
    
    if g_name not in deezer_genre_to_cross_tag:
        continue
        
    cross_tags = deezer_genre_to_cross_tag[g_name]
    
    # Step 2: Fetch top 40 charting tracks directly for this genre ID
    tracks_res = requests.get(
        f"https://api.deezer.com/chart/{g_id}/tracks",
        params={"limit": 40}
    ).json()
    
    for track in tracks_res.get("data", []):
        d_id = track.get("id")
        if d_id in seen_deezer_ids:
            continue
        seen_deezer_ids.add(d_id)
        
        title = escape_sql(track.get("title", "Unknown Track"))[:255]
        artist = escape_sql(track.get("artist", {}).get("name", "Unknown Artist"))[:255]
        album = escape_sql(track.get("album", {}).get("title", "Unknown Album"))[:255]
        duration = track.get("duration") or 180
        album_obj = track.get("album", {})
        album = escape_sql(album_obj.get("title", "Unknown Album"))[:255]
        release_year = escape_sql(get_album_release_year(album_obj.get("id")))

        cover_url = album_obj.get("cover_big")
        image_url = f"'{escape_sql(cover_url)}'" if cover_url else "NULL"
        
        m_id = media_id_counter
        media_id_counter += 1
        
        sql_lines.append(
            f"INSERT INTO media (mediaId, mediaType, title, releaseYear, imageURL) "
            f"VALUES ({m_id}, 'music', '{title}', '{release_year}', {image_url});"
        )
        sql_lines.append(
            f"INSERT INTO music_track (mediaId, artistName, albumName, durationSeconds) "
            f"VALUES ({m_id}, '{artist}', '{album}', {duration});"
        )
        link_media_tags(m_id, [g_name] + cross_tags)
    time.sleep(0.1)


with open(OUTPUT_FILE, "w", encoding="utf-8") as f:
    f.write("\n".join(sql_lines))

print(f"Done! Generated {media_id_counter - 1} total media rows and {tag_id_counter - 1} unique tags in {OUTPUT_FILE}.")
