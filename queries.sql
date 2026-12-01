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