/**
 * Code derived from starter code provided for a CSCI 6370 project developed by Dr. Sami Menik
 * 
 * Copyright (c) 2026 Sami Menik, PhD. All rights reserved.
 */

package uga.group2.cs6370.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import uga.group2.cs6370.dtos.RegisterRequest;
import uga.group2.cs6370.services.UserService;

import java.sql.SQLException;
import java.util.Map;

@RestController
@RequestMapping("/api/register")
public class RegistrationController {

    // UserService has user login and registration related functions.
    private final UserService userService;

    /**
     * See notes in AuthInterceptor.java regarding how this works 
     * through dependency injection and inversion of control.
     */
    @Autowired
    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    /**
     * This handles user registration form submissions.
     * See notes from LoginController.java.
     */
    @PostMapping
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        // Passwords should have at least 3 chars.
        if (request.password() == null || request.password().trim().length() < 3) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Passwords should have at least 3 nonempty letters."));
        }

        // If the password repeat does not match the password return an error message
        if (!request.password().equals(request.passwordRepeat())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Passwords do not match."));
        }

        try {
            boolean registrationSuccess = userService.registerUser(
                    request.username(),
                    request.password(),
                    request.firstName(),
                    request.lastName()
            );

            if (registrationSuccess) {
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body(Map.of("message", "Registration successful."));
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "Registration failed. Please try again."));
            }
        } catch (SQLException e) {
            // Handles unique constraint violations (e.g., duplicate username)
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Username already exists or database error: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An unexpected error occurred: " + e.getMessage()));
        }
    }

}
