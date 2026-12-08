-- Create the database.
create database if not exists media_finder;

-- Use the created database.
use media_finder;

-- Create the user table.
create table if not exists user (
    userId int auto_increment,
    username varchar(255) not null,
    password varchar(255) not null,
    firstName varchar(255) not null,
    lastName varchar(255) not null,
    primary key (userId),
    unique (username),
    constraint userName_min_length check (char_length(trim(userName)) >= 2),
    constraint firstName_min_length check (char_length(trim(firstName)) >= 2),
    constraint lastName_min_length check (char_length(trim(lastName)) >= 2)
);

-- Create the media table
create table if not exists media (
    mediaId int auto_increment,
    mediaType enum('movie', 'TV', 'music') not null,
    title varchar(255) not null,
    releaseYear varchar(10) not null,
    imageURL varchar(500),
    primary key (mediaId)
);

-- Create the movie table
create table if not exists movie (
    mediaId int,
    overview text not null,
    runtimeMinutes int not null,
    tmdbRating varchar(255) not null,
    primary key (mediaId),
    foreign key (mediaId) references media(mediaId) on delete cascade
);

-- Create the tv_show table
create table if not exists tv_show (
    mediaId int,
    overview text not null,
    seasonCount int not null,
    tmdbRating varchar(255) not null,
    primary key (mediaId),
    foreign key (mediaId) references media(mediaId) on delete cascade
);

-- Create the music_track table
create table if not exists music_track (
    mediaId int,
    artistName varchar(255) not null,
    albumName varchar(255) not null,
    durationSeconds int not null,
    primary key (mediaId),
    foreign key (mediaId) references media(mediaId) on delete cascade
);

-- Create the tag table
create table if not exists tag (
    tagId int auto_increment,
    tagName varchar(255) not null,
    primary key (tagId)
);

-- Create the favorites table
create table if not exists favorites (
    userId int,
    mediaId int,
    primary key (userId, mediaId),
    foreign key (userId) references user(userId),
    foreign key (mediaId) references media(mediaId)
);

-- Create the media_tags table
create table if not exists media_tags (
    mediaId int,
    tagId int,
    primary key (mediaId, tagId),
    foreign key (mediaId) references media(mediaId),
    foreign key (tagId) references tag(tagId)
);

-- Create indexes
create index idx_tag_name on tag(tagName);

create index idx_media_type_title on media(mediaType, title);