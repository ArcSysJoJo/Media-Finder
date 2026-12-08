-- Registration Page

/*
Registers a new user with the given details.

Page URL: http://localhost:5173/login (the login page has a "Create one" option for registering)
*/
insert into user (username, password, firstName, lastName) values (?, ?, ?, ?)


-- Login Page

/*
Tries to retrieve a single user from the database given a username.
If the username is valid, the result of this query is then used to check the password for authentication.

Page URL: http://localhost:5173/login
*/
select * from user where username = ?


-- Edit Profile (opened by the "Profile" button in the navbar)

/*
Updates the logged in user's first and last name.

Page URL: available on every page after logging in, e.g. http://localhost:5173/
*/
update user set firstName = ?, lastName = ? where userId = ?

/*
Gets the logged in user's stored password hash, to check the current password before changing it.
Only runs if a new password was typed.

Page URL: available on every page after logging in, e.g. http://localhost:5173/
*/
select password from user where userId = ?

/*
Updates the logged in user's password (stored as a bcrypt hash). 

Page URL: available on every page after logging in, e.g. http://localhost:5173/
*/
update user set password = ? where userId = ?


-- Home Page

/*
Retrieves limit number of Media objects (including their tags) from the database to render on the home page.
Optional filters are dynamically added to the query using %s and .formatted() based on input parameters.

Possible options for first %s:
    "where mediaType = ?"

    """
    where ? in
        (select T.tagName
        from media_tags MT
        left join tag T
            on MT.tagId = T.tagId
        where MT.mediaId = media.mediaId)
    """

    """
    where mediaType = ?
        and ? in
            (select T.tagName
            from media_tags MT
            left join tag T
                on MT.tagId = T.tagId
            where MT.mediaId = media.mediaId)
    """

Possible options for second %s:
    "order by releaseYear desc"
    "order by title"

Page URL: http://localhost:5173/ &http://localhost:5173/reccomdendations
*/
with M as (
    select mediaId, mediaType, title, releaseYear, imageURL
    from media
    %s
    %s
    limit ?
)
select M.mediaId, M.mediaType, M.title, M.releaseYear, M.imageURL, T.tagId, T.tagName
from M
left join media_tags MT
    on M.mediaId = MT.mediaId
left join tag T
    on MT.tagId = T.tagId


-- Media Details Page

/*
Retrieves a single piece of media with its type-specific details (overview, runtime, rating for movies;
seasons for TV; artist, album, duration for music) and its tags, for the details page.
The %s is replaced with the table for the media's type: movie, tv_show, or music_track.

Page URL: http://localhost:5173/:mediatype/:mediaId (for example http://localhost:5173/movie/1)
*/
select *
from media M
join %s X on M.mediaid = X.mediaid
left join media_tags MT
    on M.mediaId = MT.mediaId
left join tag T
    on MT.tagId = T.tagId
where M.mediaid = ?

/*
Retrieves up to limit (currently 10) pieces of media of the same type that are most similar to the one being viewed,
with their tags, for the "More like this" row on the details page.
Similarity is the number of tags two pieces of media share: "similar" joins media_tags to itself on tagId
to find every other piece of media sharing at least one tag with this one, counts the shared tags per piece of media,
and keeps the top results. The outer query then attaches each result's tags.
Results are ordered by most shared tags first, then by title.

Parameters: the viewed media's mediaId, its mediaType, and the limit.

Page URL: http://localhost:5173/:mediatype/:mediaId (for example http://localhost:5173/movie/1)
*/
with similar as (
    select M.mediaId, M.mediaType, M.title, M.releaseYear, M.imageURL,
           count(*) as sharedTags
    from media_tags MT1
    join media_tags MT2
        on MT1.tagId = MT2.tagId
       and MT2.mediaId != MT1.mediaId
    join media M
        on M.mediaId = MT2.mediaId
    where MT1.mediaId = ?
      and M.mediaType = ?
    group by M.mediaId, M.mediaType, M.title, M.releaseYear, M.imageURL
    order by sharedTags desc, M.title
    limit ?
)
select S.*, T.tagId, T.tagName
from similar S
left join media_tags MT on S.mediaId = MT.mediaId
left join tag T on MT.tagId = T.tagId
order by S.sharedTags desc, S.title, S.mediaId


-- Favorites

/*
Adds a piece of media to the logged-in user's favorites when they click the star on a media card.

Page URLs: http://localhost:5173/, http://localhost:5173/favorites, http://localhost:5173/recommendations
(every page that shows media cards)
*/
INSERT INTO favorites (userId, mediaId) VALUES (?, ?)

/*
Removes a piece of media from the logged-in user's favorites when they click a filled star.

Page URLs: http://localhost:5173/, http://localhost:5173/favorites, http://localhost:5173/recommendations
*/
DELETE FROM favorites WHERE userId = ? AND mediaId = ?

/*
Retrieves all of the logged-in user's favorites with their tags.
Used to list the favorites page, to fill in the stars on media cards, as the starting point of the
tag-based recommendations, and to build the user's taste summary for the chat assistant.

Page URLs: http://localhost:5173/favorites, http://localhost:5173/, http://localhost:5173/recommendations
*/
SELECT
    m.mediaId,
    m.mediaType,
    m.title,
    m.releaseYear,
    m.imageURL,
    t.tagId,
    t.tagName
FROM favorites f
JOIN media m
    ON f.mediaId = m.mediaId
LEFT JOIN media_tags mt
    ON m.mediaId = mt.mediaId
LEFT JOIN tag t
    ON mt.tagId = t.tagId
WHERE f.userId = ?
ORDER BY m.title, t.tagName


-- Recommendations Page

/*
Retrieves every user's favorites as (userId, mediaId) pairs for collaborative filtering:
the recommendation engine compares the logged-in user's favorites with every other user's
(Jaccard similarity) and recommends what similar users favorited.

The recommendations page also reuses two queries listed above: the user's favorites (for the
tag frequency map) and the home page media query (to get every candidate of a type with its tags).

Page URL: http://localhost:5173/recommendations
*/
SELECT userId, mediaId
FROM favorites


-- Chat Assistant (Recommendations Page)

/*
The chat assistant writes its own SELECT queries at runtime from the user's question, so there is no
fixed query to list. 

The queries below are real examples the assistant wrote during testing.

Page URL: http://localhost:5173/recommendations
*/

-- Example: "how many horror movies are there?"
SELECT COUNT(DISTINCT m.mediaId) AS horror_movie_count
FROM media m
JOIN movie mo ON m.mediaId = mo.mediaId
JOIN media_tags mt ON m.mediaId = mt.mediaId
JOIN tag t ON mt.tagId = t.tagId
WHERE m.mediaType = 'movie'
  AND t.tagName = 'Horror';

-- Example: "which of my favorites came out before 2000?" (userId comes from the session)
SELECT m.title, m.mediaType, m.releaseYear
FROM media m
JOIN favorites f ON f.mediaId = m.mediaId
WHERE f.userId = ?
  AND CAST(m.releaseYear AS UNSIGNED) < 2000
LIMIT 50;

-- Example: "5 newest TV shows"
SELECT title, mediaType, releaseYear
FROM media
WHERE mediaType = 'TV'
ORDER BY CAST(releaseYear AS UNSIGNED) DESC
LIMIT 5;
