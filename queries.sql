-- Registration Page

/*
Registers a new user with the given details.

Page URL: http://localhost:5173/register
*/
insert into user (username, password, firstName, lastName) values (?, ?, ?, ?)


-- Login Page

/*
Tries to retrieve a single user from the database given a username.
If the username is valid, the result of this query is then used to check the password for authentication.

Page URL: http://localhost:5173/login
*/
select * from user where username = ?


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

Page URL: http://localhost:5173/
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
