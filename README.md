# CSCI-6370-Term-Project | Media Finder
Make a database driven app of media consumption habits (e.g. music, tv shows, movies) and it can give recommendations. It can make recommendations based on different types of media (e.g. recommend a tv show based on someone's music taste) and other users with similiar taste.
---
# Contributions
- Quentin
    - Created the chatbot system
    - Seeded the database with the fake users
    - Created the baseline frontend for the app which was added upon by others
- Nathan
    - Created draft for `prelim.pdf`
    - Created ER Model and `db_design.pdf`
    - Created `ddl.sql` and `generate_seed.py` to generate `data.sql`
    - Created `datasource.txt`
    - Added the Java `models` files
    - Implemented User Signup and Login backend
    - Implemented Home Page backend
- Jack
    - Implemented recommendation engine backend
    - Added collaborative filtering to recommendation algorithm
    - Wrote frontend for recommendation page
- Kyle
    - Implemented Favorite backend
    - Wrote front-end for favoriting using star button
- Evan
    - Implemented the details page for individual media in the frontend and backend
    - Added the "more like this" frontend/backend functionality
    - Wrote frontend for favoriting on details page and optimized frontend favoriting logic
---
# Stack
Backend:
- Spring Boot built with maven
Frontend:
- React + Typescript built with Vite
- React Router for pages instead of Springboot routing since it is easier imo
---
# Run
```bash
# load db (once)
docker exec -i mysql-server-x370 mysql -uroot -pmysqlpass < ddl.sql
docker exec -i mysql-server-x370 mysql -uroot -pmysqlpass < data.sql
# data.sql includes demo users, e.g. log in as seed_maya / seedpass123

# secrets, then fill it in
cp .env.example .env

# read-only chatbot db user (uses CHAT_DB_PASSWORD from .env)
sed "s/CHANGE_ME/$(grep '^CHAT_DB_PASSWORD=' .env | cut -d= -f2)/g" chat_user.sql | docker exec -i mysql-server-x370 mysql -uroot -pmysqlpass

# dev: two terminals, open http://localhost:5173
mvn spring-boot:run
cd frontend && npm install && npm run dev
```
---
AI Usage:
- AI was used to assist in the structure setup for the springboot + react combo to get things initially working dummy code.
- AI was used to assist in creating the Python script (`generate_seed.py`) that generated `data.sql`
- AI was used to assist in designing of the frontend as I (quentin) am not the best at frontend work
- AI was used to assist in creating the demo users and favorites at the end of data.sql since it is difficult to come up with large user data and favorites to test the reccomendation engine
- AI was used to learn how to setup a second data source in a spring project
- AI was used to assist in the prompting and tooling for the chat bot as it is fairly complex and no one has experience making AI apps with springboot in the group