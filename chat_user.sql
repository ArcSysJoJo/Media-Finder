-- Setup: replace CHANGE_ME below with the CHAT_DB_PASSWORD from your .env, then run this file as root.

CREATE USER IF NOT EXISTS 'chatbot'@'%' IDENTIFIED BY 'CHANGE_ME';
ALTER USER 'chatbot'@'%' IDENTIFIED BY 'CHANGE_ME';

GRANT SELECT ON media_finder.media       TO 'chatbot'@'%';
GRANT SELECT ON media_finder.movie       TO 'chatbot'@'%';
GRANT SELECT ON media_finder.tv_show     TO 'chatbot'@'%';
GRANT SELECT ON media_finder.music_track TO 'chatbot'@'%';
GRANT SELECT ON media_finder.tag         TO 'chatbot'@'%';
GRANT SELECT ON media_finder.media_tags  TO 'chatbot'@'%';
GRANT SELECT ON media_finder.favorites   TO 'chatbot'@'%';
