# CSCI-6370-Term-Project | Media Finder
Make database of media consumption habits (e.g. music, tv shows, movies) and it can give recommendations. It can make recommendations based on different types of media (e.g. recommend a tv show based on someone's music taste)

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

# optional fake users (password: seedpass123)
docker exec -i mysql-server-x370 mysql -uroot -pmysqlpass < seed_users.sql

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
- AI was used to assist in creating the seed_users.sql script since it is difficult to come up with large user data and favorites to test the reccomendation engine
- AI was used to learn how to setup a second data source in a spring project
- AI was used to assist in the prompting and tooling for the chat bot as it is fairly complex and no one has experience making AI apps with springboot in the group