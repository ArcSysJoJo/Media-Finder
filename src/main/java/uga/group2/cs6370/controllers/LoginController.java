/**
 * Code derived from starter code provided for a CSCI 6370 project developed by Dr. Sami Menik
 * 
 * Copyright (c) 2026 Sami Menik, PhD. All rights reserved.
 */

package uga.group2.cs6370.controllers;

import java.sql.SQLException;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import uga.group2.cs6370.dtos.LoginRequest;
import uga.group2.cs6370.services.UserService;

/**
 * This is the controller that handles /login URL.
 */
@RestController
@RequestMapping("/api/login")
public class LoginController {

    // UserService has user login and registration related functions.
    private final UserService userService;

    /**
     * See notes in AuthInterceptor.java regarding how this works 
     * through dependency injection and inversion of control.
     */
    @Autowired
    public LoginController(UserService userService) {
        this.userService = userService;
    }

    /**
     * This handles the /login form submission.
     */
    @PostMapping
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            boolean isAuthenticated = userService.authenticate(request.username(), request.password());
            
            if (isAuthenticated) {
                // Return the User object as JSON (200 OK)
                return ResponseEntity.ok(userService.getLoggedInUser());
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Invalid username or password."));
            }
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Authentication failed. Please try again."));
        }
    }

}
