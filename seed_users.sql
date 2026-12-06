-- Seed users with themed favorites, for testing collaborative filtering.
-- Generated from the media in data.sql; mediaIds assume data.sql was loaded into a fresh database.
-- Safe to rerun: it deletes the seed_ users first.
-- Every seed user's password is: seedpass123

use media_finder;

delete f from favorites f join user u on f.userId = u.userId where u.username like 'seed\_%';
delete from user where username like 'seed\_%';

-- seed_maya: kids
insert into user (username, password, firstName, lastName) values ('seed_maya', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Maya', 'Chen');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,  204),  -- movie: WALL·E
    (@u,  286),  -- movie: The Nightmare Before Christmas
    (@u,  728),  -- TV: Chiikawa
    (@u,  681),  -- TV: Ninjago: Masters of Spinjitzu
    (@u,  663),  -- TV: SpongeBob SquarePants
    (@u,  159),  -- movie: The Lion King
    (@u,  260),  -- movie: Toy Story 2
    (@u,  433),  -- TV: Doraemon
    (@u,  500),  -- TV: Ninja Boy Rantaro
    (@u, 1263),  -- music: Let There Be Rock
    (@u,  113);  -- movie: Zootopia 2

-- seed_owen: kids + fantasy
insert into user (username, password, firstName, lastName) values ('seed_owen', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Owen', 'Brooks');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,  625),  -- TV: Peppa Pig
    (@u,  196),  -- movie: Finding Nemo
    (@u,  681),  -- TV: Ninjago: Masters of Spinjitzu
    (@u,  433),  -- TV: Doraemon
    (@u,  798),  -- TV: The Loud House
    (@u,  500),  -- TV: Ninja Boy Rantaro
    (@u,  632),  -- TV: Rugrats
    (@u,  159),  -- movie: The Lion King
    (@u,  286),  -- movie: The Nightmare Before Christmas
    (@u,  616),  -- TV: PAW Patrol
    (@u,  663),  -- TV: SpongeBob SquarePants
    (@u,  142),  -- movie: Harry Potter and the Prisoner of Azkaban
    (@u,  119),  -- movie: Doctor Strange in the Multiverse of Madness
    (@u,   72),  -- movie: The Lord of the Rings: The Fellowship of the Ring
    (@u,   32),  -- movie: Ramayana: Rise of a Legend
    (@u,   83),  -- movie: Wildwood
    (@u, 1095),  -- music: Get On the Right Track
    (@u,  184);  -- movie: Avatar: The Way of Water

-- seed_lena: kids + pop
insert into user (username, password, firstName, lastName) values ('seed_lena', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Lena', 'Ortiz');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,  228),  -- movie: My Neighbor Totoro
    (@u,  196),  -- movie: Finding Nemo
    (@u,  728),  -- TV: Chiikawa
    (@u,  758),  -- TV: HANAKAPPA
    (@u,  724),  -- TV: Xou da Xuxa
    (@u,  625),  -- TV: Peppa Pig
    (@u,  159),  -- movie: The Lion King
    (@u,  798),  -- TV: The Loud House
    (@u,  663),  -- TV: SpongeBob SquarePants
    (@u,  286),  -- movie: The Nightmare Before Christmas
    (@u,  810),  -- music: stupid song
    (@u,  804),  -- music: Nicole Kidman
    (@u,  809),  -- music: Step Into Christmas (Remastered 1995)
    (@u, 1069),  -- music: Started To Glow
    (@u,  446);  -- TV: Phineas and Ferb

-- seed_marcus: scifi
insert into user (username, password, firstName, lastName) values ('seed_marcus', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Marcus', 'Reed');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,    1),  -- movie: Iron Man
    (@u,  307),  -- movie: Godzilla: King of the Monsters
    (@u,   58),  -- movie: Avengers: Endgame
    (@u,   59),  -- movie: Avengers: Infinity War
    (@u,   78),  -- movie: The Matrix
    (@u,    2),  -- movie: The Hunger Games: Sunrise on the Reaping
    (@u,   55),  -- movie: Inception
    (@u,   80),  -- movie: Colony
    (@u,  141),  -- movie: Spider-Man
    (@u,  372),  -- movie: PAW Patrol: The Dino Movie
    (@u,  831);  -- music: It's Christmas Time Again

-- seed_priya: scifi + fantasy
insert into user (username, password, firstName, lastName) values ('seed_priya', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Priya', 'Nair');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,   43),  -- movie: The Hunger Games: The Ballad of Songbirds & Snakes
    (@u,   80),  -- movie: Colony
    (@u,   74),  -- movie: The Fantastic 4: First Steps
    (@u,  141),  -- movie: Spider-Man
    (@u,   59),  -- movie: Avengers: Infinity War
    (@u,   12),  -- movie: Hope
    (@u,   55),  -- movie: Inception
    (@u,   67),  -- movie: Spider-Man: No Way Home
    (@u,  307),  -- movie: Godzilla: King of the Monsters
    (@u,   27),  -- movie: The Hunger Games: Catching Fire
    (@u,    4),  -- movie: Spider-Man: Brand New Day
    (@u,   77),  -- movie: The Hunger Games: Mockingjay - Part 2
    (@u,  107),  -- movie: Forgotten Island
    (@u,  133),  -- movie: The Hobbit: An Unexpected Journey
    (@u,   97),  -- movie: The Lord of the Rings: The Return of the King
    (@u,   72),  -- movie: The Lord of the Rings: The Fellowship of the Ring
    (@u, 1234),  -- music: I CARE: FAYE WEBSTER VERSION
    (@u,  248);  -- movie: The Truman Show

-- seed_jonah: scifi + rock
insert into user (username, password, firstName, lastName) values ('seed_jonah', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Jonah', 'Walsh');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,    3),  -- movie: Avengers: Doomsday
    (@u,  307),  -- movie: Godzilla: King of the Monsters
    (@u,   55),  -- movie: Inception
    (@u,   80),  -- movie: Colony
    (@u,   77),  -- movie: The Hunger Games: Mockingjay - Part 2
    (@u,   58),  -- movie: Avengers: Endgame
    (@u,    4),  -- movie: Spider-Man: Brand New Day
    (@u,   59),  -- movie: Avengers: Infinity War
    (@u,    2),  -- movie: The Hunger Games: Sunrise on the Reaping
    (@u,   12),  -- movie: Hope
    (@u,   27),  -- movie: The Hunger Games: Catching Fire
    (@u,    1),  -- movie: Iron Man
    (@u,  899),  -- music: Jump (2015 Remaster)
    (@u,  892),  -- music: I Can Feel It
    (@u,  898),  -- music: If You Wanna Be Adored
    (@u,  900),  -- music: Dreaming
    (@u,  661),  -- TV: Casualty
    (@u, 1121);  -- music: Warm In December (Edit)

-- seed_dana: horror
insert into user (username, password, firstName, lastName) values ('seed_dana', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Dana', 'Kowalski');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,   28),  -- movie: Whalefall
    (@u,  158),  -- movie: Get Out
    (@u,  324),  -- movie: Onslaught
    (@u,  362),  -- movie: 28 Years Later
    (@u,   16),  -- movie: Clayface
    (@u,  219),  -- movie: Great White Waters
    (@u,  263),  -- movie: Barbarian
    (@u,   82),  -- movie: Insidious: Out of the Further
    (@u,  245),  -- movie: Hereditary
    (@u,  130),  -- movie: Sinners
    (@u,  573),  -- TV: The X-Files
    (@u,  529);  -- TV: South Park

-- seed_victor: horror + rock
insert into user (username, password, firstName, lastName) values ('seed_victor', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Victor', 'Hale');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,   31),  -- movie: Beware Boiúna
    (@u,   11),  -- movie: Other Mommy
    (@u,  263),  -- movie: Barbarian
    (@u,  187),  -- movie: The Shining
    (@u,   82),  -- movie: Insidious: Out of the Further
    (@u,   16),  -- movie: Clayface
    (@u,   28),  -- movie: Whalefall
    (@u,  158),  -- movie: Get Out
    (@u,   51),  -- movie: Fall 2: Deadpoint
    (@u,  324),  -- movie: Onslaught
    (@u,  219),  -- movie: Great White Waters
    (@u,   34),  -- movie: Obsession
    (@u,  900),  -- music: Dreaming
    (@u,  884),  -- music: Little Drummer Boy
    (@u,  891),  -- music: Call Me
    (@u,  899),  -- music: Jump (2015 Remaster)
    (@u,  896),  -- music: Livin' On A Prayer
    (@u,  276),  -- movie: Rocky
    (@u, 1134);  -- music: Christmas Time Is Here

-- seed_nora: crime
insert into user (username, password, firstName, lastName) values ('seed_nora', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Nora', 'Lindqvist');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,  703),  -- TV: Elementary
    (@u,  598),  -- TV: Who's the Murderer
    (@u,  534),  -- TV: Midsomer Murders
    (@u,  161),  -- movie: The Vanished
    (@u,  485),  -- TV: Criminal Minds
    (@u,  484),  -- TV: Shetland
    (@u,  569),  -- TV: The Blacklist
    (@u,  481),  -- TV: CSI: Crime Scene Investigation
    (@u,   47),  -- movie: The Godfather
    (@u,  493);  -- TV: You Hee-yeol's Sketchbook

-- seed_sam: crime + horror
insert into user (username, password, firstName, lastName) values ('seed_sam', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Sam', 'Okafor');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,  734),  -- TV: Dexter: Resurrection
    (@u,  703),  -- TV: Elementary
    (@u,   90),  -- movie: The Batman
    (@u,  556),  -- TV: Dexter
    (@u,  161),  -- movie: The Vanished
    (@u,  299),  -- movie: Knives Out
    (@u,  598),  -- TV: Who's the Murderer
    (@u,  533),  -- TV: CSI: Miami
    (@u,  534),  -- TV: Midsomer Murders
    (@u,  596),  -- TV: AIBOU: Tokyo Detective Duo
    (@u,   76),  -- movie: Se7en
    (@u,   11),  -- movie: Other Mommy
    (@u,   31),  -- movie: Beware Boiúna
    (@u,  219),  -- movie: Great White Waters
    (@u,   16),  -- movie: Clayface
    (@u,  170),  -- movie: Logan
    (@u, 1260);  -- music: Mother

-- seed_elise: romance + lovesong
insert into user (username, password, firstName, lastName) values ('seed_elise', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Elise', 'Moreau');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,   86),  -- movie: 9 Songs
    (@u,  305),  -- movie: Eternal Sunshine of the Spotless Mind
    (@u,  327),  -- movie: Fifty Shades of Grey
    (@u,  302),  -- movie: Lost in Beijing
    (@u,   65),  -- movie: Titanic
    (@u,  274),  -- movie: My Fault
    (@u,  134),  -- movie: Forrest Gump
    (@u,  171),  -- movie: Obsessed
    (@u,  247),  -- movie: Fifty Shades Freed
    (@u,  809),  -- music: Step Into Christmas (Remastered 1995)
    (@u,  812),  -- music: take me home (4 christmas)
    (@u,  817),  -- music: Christmas Eve / Sarajevo 12/24 (Instrumental)
    (@u,  804),  -- music: Nicole Kidman
    (@u,  701),  -- TV: Bonanza
    (@u,  270);  -- movie: Saving Private Ryan

-- seed_gabe: romance
insert into user (username, password, firstName, lastName) values ('seed_gabe', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Gabe', 'Santos');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,  333),  -- movie: Sense and Sensibility
    (@u,  247),  -- movie: Fifty Shades Freed
    (@u,  302),  -- movie: Lost in Beijing
    (@u,   65),  -- movie: Titanic
    (@u,  285),  -- movie: Little Women
    (@u,  305),  -- movie: Eternal Sunshine of the Spotless Mind
    (@u,  102),  -- movie: Perfect Liars
    (@u,  134),  -- movie: Forrest Gump
    (@u,  147),  -- movie: Twilight
    (@u,  327),  -- movie: Fifty Shades of Grey
    (@u,  256),  -- movie: Room in Rome
    (@u,  212),  -- movie: The Maze Runner
    (@u, 1129);  -- music: You're a Mean One, Mr. Grinch

-- seed_iris: fantasy
insert into user (username, password, firstName, lastName) values ('seed_iris', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Iris', 'Bennett');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,  107),  -- movie: Forgotten Island
    (@u,  135),  -- movie: Shang-Chi and the Legend of the Ten Rings
    (@u,    6),  -- movie: The Odyssey
    (@u,   98),  -- movie: Avatar: Fire and Ash
    (@u,  142),  -- movie: Harry Potter and the Prisoner of Azkaban
    (@u,  119),  -- movie: Doctor Strange in the Multiverse of Madness
    (@u,  217),  -- movie: Harry Potter and the Half-Blood Prince
    (@u,  227),  -- movie: Harry Potter and the Deathly Hallows: Part 2
    (@u,  133),  -- movie: The Hobbit: An Unexpected Journey
    (@u,  148),  -- movie: The Lord of the Rings: The Two Towers
    (@u,  570),  -- TV: Doraemon
    (@u, 1076);  -- music: Red Red Wine

-- seed_theo: fantasy + scifi
insert into user (username, password, firstName, lastName) values ('seed_theo', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Theo', 'Park');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,  115),  -- movie: Howl's Moving Castle
    (@u,  139),  -- movie: Harry Potter and the Chamber of Secrets
    (@u,   97),  -- movie: The Lord of the Rings: The Return of the King
    (@u,   32),  -- movie: Ramayana: Rise of a Legend
    (@u,  111),  -- movie: Harry Potter and the Goblet of Fire
    (@u,    6),  -- movie: The Odyssey
    (@u,  148),  -- movie: The Lord of the Rings: The Two Towers
    (@u,  135),  -- movie: Shang-Chi and the Legend of the Ten Rings
    (@u,  107),  -- movie: Forgotten Island
    (@u,   66),  -- movie: The Avengers
    (@u,    3),  -- movie: Avengers: Doomsday
    (@u,    4),  -- movie: Spider-Man: Brand New Day
    (@u,   12),  -- movie: Hope
    (@u,    1),  -- movie: Iron Man
    (@u,  650),  -- TV: What's My Line?
    (@u,  438);  -- TV: Tagesschau

-- seed_rosa: sitcom + reality
insert into user (username, password, firstName, lastName) values ('seed_rosa', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Rosa', 'Delgado');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,  745),  -- TV: Curb Your Enthusiasm
    (@u,  420),  -- TV: It's Always Sunny in Philadelphia
    (@u,  750),  -- TV: The Trapalhões
    (@u,  784),  -- TV: The Goldbergs
    (@u,  580),  -- TV: Camera Café
    (@u,  754),  -- TV: The Middle
    (@u,  412),  -- TV: Modern Family
    (@u,  421),  -- TV: Friends
    (@u,  487),  -- TV: Good Mythical Morning
    (@u,  670),  -- TV: Married... with Children
    (@u,  517),  -- TV: Home Alone
    (@u,  499),  -- TV: Markus Lanz
    (@u,  515),  -- TV: My Little Old Boy
    (@u,  506),  -- TV: Top of the Pops
    (@u,  516),  -- TV: Law of the Jungle
    (@u,  428),  -- TV: The Flash
    (@u,  379);  -- movie: Ice Age: Dawn of the Dinosaurs

-- seed_kevin: sitcom
insert into user (username, password, firstName, lastName) values ('seed_kevin', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Kevin', 'Murphy');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,  473),  -- TV: The IT Crowd
    (@u,  427),  -- TV: Seinfeld
    (@u,  426),  -- TV: Community
    (@u,  403),  -- TV: New Girl
    (@u,  675),  -- TV: Cheers
    (@u,  790),  -- TV: 30 Rock
    (@u,  750),  -- TV: The Trapalhões
    (@u,  745),  -- TV: Curb Your Enthusiasm
    (@u,  580),  -- TV: Camera Café
    (@u,  475),  -- TV: The Bridge
    (@u,   69);  -- movie: Conjuring: The Beyond

-- seed_tasha: reality + pop
insert into user (username, password, firstName, lastName) values ('seed_tasha', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Tasha', 'Greene');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,  517),  -- TV: Home Alone
    (@u,  515),  -- TV: My Little Old Boy
    (@u,  478),  -- TV: 7de Laan
    (@u,  419),  -- TV: The Voice
    (@u,  456),  -- TV: Binnelanders
    (@u,  431),  -- TV: The Tonight Show Starring Johnny Carson
    (@u,  455),  -- TV: Coronation Street
    (@u,  488),  -- TV: The View
    (@u,  499),  -- TV: Markus Lanz
    (@u,  506),  -- TV: Top of the Pops
    (@u,  811),  -- music: expectations
    (@u,  817),  -- music: Christmas Eve / Sarajevo 12/24 (Instrumental)
    (@u,  816),  -- music: One More Sleep
    (@u,  804),  -- music: Nicole Kidman
    (@u,  813),  -- music: Wonderful Christmastime (Edited Version / Remastered 2011)
    (@u,  894),  -- music: Rebel Yell
    (@u, 1182);  -- music: Gelobet seist du, Jesu Christ, BWV 91: Choral "Das hat er alles uns getan"

-- seed_walter: history + mellow
insert into user (username, password, firstName, lastName) values ('seed_walter', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Walter', 'Grant');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,   13),  -- movie: You Can See Everything
    (@u,  300),  -- movie: Madden
    (@u,  208),  -- movie: Schindler's List
    (@u,  239),  -- movie: Fury
    (@u,  138),  -- movie: I Play Rocky
    (@u,   93),  -- movie: LA BOLA NEGRA
    (@u,  747),  -- TV: Chiisana Tabi
    (@u,  564),  -- TV: Bares für Rares
    (@u,  795),  -- TV: Lecture Room
    (@u, 1051),  -- music: The Times They Are A-Changin'
    (@u, 1053),  -- music: I Just Can't Believe That We're Friends
    (@u, 1038),  -- music: Have Heaven
    (@u, 1039),  -- music: Stargazing
    (@u,  419),  -- TV: The Voice
    (@u,  509);  -- TV: As Beautiful As You

-- seed_andre: hiphop
insert into user (username, password, firstName, lastName) values ('seed_andre', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Andre', 'Jackson');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,  844),  -- music: E85
    (@u,  846),  -- music: Circles
    (@u,  843),  -- music: Cinderella (feat. Ty Dolla $ign)
    (@u,  858),  -- music: Sabotage
    (@u,  842),  -- music: Hell At Night (feat. Ella Langley)
    (@u,  856),  -- music: Lose Yourself
    (@u,  847),  -- music: luther
    (@u,  857),  -- music: Don't Go Breaking My Heart
    (@u,  860),  -- music: Killing Me Softly With His Song
    (@u,  404),  -- TV: The Wire
    (@u, 1059);  -- music: There's a Rugged Road (Remastered)

-- seed_keisha: hiphop + pop
insert into user (username, password, firstName, lastName) values ('seed_keisha', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Keisha', 'Williams');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,  852),  -- music: Fight For Your Right
    (@u,  855),  -- music: FromHere (feat. Snoop Dogg & October London)
    (@u,  850),  -- music: Janice STFU
    (@u,  851),  -- music: PIMP
    (@u,  843),  -- music: Cinderella (feat. Ty Dolla $ign)
    (@u,  860),  -- music: Killing Me Softly With His Song
    (@u,  853),  -- music: Agora Hills
    (@u,  854),  -- music: Ready or Not
    (@u,  858),  -- music: Sabotage
    (@u,  809),  -- music: Step Into Christmas (Remastered 1995)
    (@u,  803),  -- music: All I Want for Christmas Is You
    (@u,  814),  -- music: My Only Wish (This Year)
    (@u,  320),  -- movie: Bad Boys for Life
    (@u,  910);  -- music: Panama (2015 Remaster)

-- seed_liam: rock
insert into user (username, password, firstName, lastName) values ('seed_liam', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Liam', 'Foster');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,  883),  -- music: Rockin' Around The Christmas Tree
    (@u,  887),  -- music: Everybody Wants To Rule The World
    (@u,  895),  -- music: Everywhere (2017 Remaster)
    (@u,  886),  -- music: Pour Some Sugar On Me
    (@u,  881),  -- music: Hey Skinny Santa!
    (@u,  897),  -- music: You Shook Me All Night Long
    (@u,  885),  -- music: I Wish It Could Be Christmas Every Day
    (@u,  888),  -- music: Should I Stay or Should I Go (Remastered)
    (@u,  882),  -- music: Happy Xmas (War Is Over) (Ultimate Mix)
    (@u,  892),  -- music: I Can Feel It
    (@u,  893),  -- music: Dancing In the Dark
    (@u,  894),  -- music: Rebel Yell
    (@u, 1204),  -- music: Eye of the Tiger
    (@u, 1171);  -- music: Ode To Joyful

-- seed_hannah: rock + scifi
insert into user (username, password, firstName, lastName) values ('seed_hannah', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Hannah', 'Schmidt');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,  881),  -- music: Hey Skinny Santa!
    (@u,  887),  -- music: Everybody Wants To Rule The World
    (@u,  889),  -- music: Edge of the Earth
    (@u,  895),  -- music: Everywhere (2017 Remaster)
    (@u,  882),  -- music: Happy Xmas (War Is Over) (Ultimate Mix)
    (@u,  888),  -- music: Should I Stay or Should I Go (Remastered)
    (@u,  884),  -- music: Little Drummer Boy
    (@u,  886),  -- music: Pour Some Sugar On Me
    (@u,  899),  -- music: Jump (2015 Remaster)
    (@u,  890),  -- music: Sweet Child O' Mine
    (@u,    2),  -- movie: The Hunger Games: Sunrise on the Reaping
    (@u,  307),  -- movie: Godzilla: King of the Monsters
    (@u,  234),  -- movie: Kamen Rider ZEZTZ: Farewell Mission
    (@u,   12),  -- movie: Hope
    (@u, 1173),  -- music: This Time Of Year
    (@u,  548);  -- TV: Hello Saturday

-- seed_clara: mellow
insert into user (username, password, firstName, lastName) values ('seed_clara', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Clara', 'Rossi');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u, 1047),  -- music: I Don't Intend to Spend Christmas Without You
    (@u, 1049),  -- music: Right Back to It
    (@u, 1035),  -- music: Psychopath
    (@u, 1040),  -- music: Flake
    (@u, 1051),  -- music: The Times They Are A-Changin'
    (@u, 1042),  -- music: By and By
    (@u, 1044),  -- music: La Playa (Instrumental)
    (@u, 1037),  -- music: Take Me Home, Country Roads (Original Version)
    (@u,  959),  -- music: Dracula (with JENNIE)
    (@u,  644);  -- TV: Stranger Things

-- seed_felix: mellow + history
insert into user (username, password, firstName, lastName) values ('seed_felix', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Felix', 'Novak');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u, 1051),  -- music: The Times They Are A-Changin'
    (@u, 1039),  -- music: Stargazing
    (@u, 1052),  -- music: My Man on Love (Remastered)
    (@u, 1054),  -- music: Good To Be (Acoustic)
    (@u, 1036),  -- music: Fast Car
    (@u, 1043),  -- music: Have A Little Faith In Me
    (@u, 1038),  -- music: Have Heaven
    (@u, 1053),  -- music: I Just Can't Believe That We're Friends
    (@u, 1042),  -- music: By and By
    (@u, 1047),  -- music: I Don't Intend to Spend Christmas Without You
    (@u,  208),  -- movie: Schindler's List
    (@u,  300),  -- movie: Madden
    (@u,   89),  -- movie: Oppenheimer
    (@u,  314),  -- movie: Hacksaw Ridge
    (@u,  375),  -- movie: Green Book
    (@u,  798),  -- TV: The Loud House
    (@u,  861);  -- music: Feel Good Inc.

-- seed_zoe: pop + kids
insert into user (username, password, firstName, lastName) values ('seed_zoe', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Zoe', 'Kim');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,  817),  -- music: Christmas Eve / Sarajevo 12/24 (Instrumental)
    (@u,  811),  -- music: expectations
    (@u,  818),  -- music: Do They Know It's Christmas? (2024 Ultimate Mix)
    (@u,  813),  -- music: Wonderful Christmastime (Edited Version / Remastered 2011)
    (@u,  812),  -- music: take me home (4 christmas)
    (@u,  819),  -- music: One Wish (For Christmas)
    (@u,  820),  -- music: 2000 Miles (2007 Remaster)
    (@u,  814),  -- music: My Only Wish (This Year)
    (@u,  807),  -- music: Underneath the Tree
    (@u,  804),  -- music: Nicole Kidman
    (@u,  815),  -- music: Merry Christmas, Happy Holidays
    (@u,  758),  -- TV: HANAKAPPA
    (@u,  433),  -- TV: Doraemon
    (@u,  260),  -- movie: Toy Story 2
    (@u,  728),  -- TV: Chiikawa
    (@u,  289),  -- movie: Beauty and the Beast
    (@u,  567);  -- TV: Passions

-- seed_ruby: lovesong + romance
insert into user (username, password, firstName, lastName) values ('seed_ruby', '$2a$10$oUh3JXKIPHFiJo4udREbKOCJ4DahET4b82xdS6JjxvgS9DpDsuXwa', 'Ruby', 'Hughes');
set @u = last_insert_id();
insert into favorites (userId, mediaId) values
    (@u,  820),  -- music: 2000 Miles (2007 Remaster)
    (@u,  815),  -- music: Merry Christmas, Happy Holidays
    (@u,  818),  -- music: Do They Know It's Christmas? (2024 Ultimate Mix)
    (@u,  807),  -- music: Underneath the Tree
    (@u,  809),  -- music: Step Into Christmas (Remastered 1995)
    (@u,  814),  -- music: My Only Wish (This Year)
    (@u,  808),  -- music: Patient Zero
    (@u,  812),  -- music: take me home (4 christmas)
    (@u,  805),  -- music: Housewife
    (@u,  819),  -- music: One Wish (For Christmas)
    (@u,  816),  -- music: One More Sleep
    (@u,  232),  -- movie: The Notebook
    (@u,  353),  -- movie: Wicked
    (@u,  181),  -- movie: The Handmaiden
    (@u,  285),  -- movie: Little Women
    (@u,  515),  -- TV: My Little Old Boy
    (@u, 1272);  -- music: Run To The Hills (2015 Remaster)

