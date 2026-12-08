/**
 * Code derived from starter code provided for a CSCI 6370 project developed by Dr. Sami Menik
 * 
 * Copyright (c) 2026 Sami Menik, PhD. All rights reserved.
 */

package uga.group2.cs6370.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import uga.group2.cs6370.models.User;

/**
 * This is a service class that enables user related functions.
 * The class interacts with the database through a dataSource instance.
 * See authenticate and registerUser functions for examples.
 * This service object is spcial. It's lifetime is limited to a user session.
 * Usual services generally have application lifetime.
 */
@Service
@SessionScope
public class UserService {

    // dataSource enables talking to the database.
    private final DataSource dataSource;
    // passwordEncoder is used for password security.
    private final BCryptPasswordEncoder passwordEncoder;
    // This holds 
    private User loggedInUser = null;

    /**
     * See AuthInterceptor notes regarding dependency injection and
     * inversion of control.
     */
    @Autowired
    public UserService(DataSource dataSource) {
        this.dataSource = dataSource;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    /**
     * Authenticate user given the username and the password and
     * stores user object for the logged in user in session scope.
     * Returns true if authentication is succesful. False otherwise.
     */
    public boolean authenticate(String username, String password) throws SQLException {
        // Note the ? mark in the query. It is a place holder that we will later replace.
        final String sql = "select * from user where username = ?";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Following line replaces the first place holder with username.
            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                // Traverse the result rows one at a time.
                // Note: This specific while loop will only run at most once 
                // since username is unique.
                while (rs.next()) {
                    // Note: rs.get.. functions access attributes of the current row.
                    String storedPasswordHash = rs.getString("password");
                    boolean isPassMatch = passwordEncoder.matches(password, storedPasswordHash);
                    // Note: 
                    if (isPassMatch) {
                        int userId = rs.getInt("userId");
                        String firstName = rs.getString("firstName");
                        String lastName = rs.getString("lastName");

                        // Initialize and retain the logged in user.
                        loggedInUser = new User(userId, firstName, lastName);
                    }
                    return isPassMatch;
                }
            }
        }
        return false;
    }

    /**
     * Logs out the user.
     */
    public void unAuthenticate() {
        loggedInUser = null;
    }

    /**
     * Checks if a user is currently authenticated.
     */
    public boolean isAuthenticated() {
        return loggedInUser != null;
    }

    /**
     * Retrieves the currently logged-in user.
     */
    public User getLoggedInUser() {
        return loggedInUser;
    }

    /**
     * Registers a new user with the given details.
     * Returns true if registration is successful. If the username already exists,
     * a SQLException is thrown due to the unique constraint violation, which should
     * be handled by the caller.
     */
    public boolean registerUser(String username, String password, String firstName, String lastName)
            throws SQLException {
        // Note the ? marks in the SQL statement. They are placeholders like mentioned above.
        final String registerSql = "insert into user (username, password, firstName, lastName) values (?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
                PreparedStatement registerStmt = conn.prepareStatement(registerSql)) {
            // Following lines replace the placeholders 1-4 with values.
            registerStmt.setString(1, username);
            registerStmt.setString(2, passwordEncoder.encode(password));
            registerStmt.setString(3, firstName);
            registerStmt.setString(4, lastName);

            // Execute the statement and check if rows are affected.
            int rowsAffected = registerStmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    /**
     * Updates the logged in user's name, and their password if a new one is given.
     * Changing the password requires the current password.
     * Returns false if the current password is wrong.
     */
    public boolean updateProfile(String firstName, String lastName, String currentPassword, String newPassword)
            throws SQLException {
        int userId = loggedInUser.getUserId();
        boolean changePassword = newPassword != null && !newPassword.isBlank();

        try (Connection conn = dataSource.getConnection()) {
            // Check the current password first, so a wrong one doesn't half-save the form.
            if (changePassword) {
                String storedHash = null;
                final String hashSql = "select password from user where userId = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(hashSql)) {
                    pstmt.setInt(1, userId);
                    try (ResultSet rs = pstmt.executeQuery()) {
                        if (rs.next()) {
                            storedHash = rs.getString("password");
                        }
                    }
                }
                if (currentPassword == null || storedHash == null
                        || !passwordEncoder.matches(currentPassword, storedHash)) {
                    return false;
                }
            }

            final String nameSql = "update user set firstName = ?, lastName = ? where userId = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(nameSql)) {
                pstmt.setString(1, firstName);
                pstmt.setString(2, lastName);
                pstmt.setInt(3, userId);
                pstmt.executeUpdate();
            }

            
            if (changePassword) { // has to be the hash not the plaintext
                final String passwordSql = "update user set password = ? where userId = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(passwordSql)) {
                    pstmt.setString(1, passwordEncoder.encode(newPassword));
                    pstmt.setInt(2, userId);
                    pstmt.executeUpdate();
                }
            }
        }

        // Keep the sessions copy in sync
        loggedInUser = new User(userId, firstName, lastName);
        return true;
    }

}
