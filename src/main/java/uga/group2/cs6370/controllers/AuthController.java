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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.ResponseEntity;

import uga.group2.cs6370.dtos.LoginRequest;
import uga.group2.cs6370.services.ChatSession;
import uga.group2.cs6370.services.UserService;

import uga.group2.cs6370.models.User;

/** 
 * This is the controller that handles authentication, it just contain a /me and a /logout endpoint.
 * This is necessary because we switched to react frontend which spring cannot see directly.
 */
@RestController
@RequestMapping("/api")
public class AuthController {

    // UserService has user login and registration related functions.
    private final UserService userService;
    private final ChatSession chatSession;

    /**
    * See notes in AuthInterceptor.java regarding how this works 
    * through dependency injection and inversion of control.
    */
    @Autowired
    public AuthController(UserService userService, ChatSession chatSession) {
        this.userService = userService;
        this.chatSession = chatSession;
    }

    /**
     * This handles the /me endpoint.
     */
    @GetMapping("/me") User me() {return userService.getLoggedInUser();}

    /*
    * This handles the /logout endpoint.
    */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        userService.unAuthenticate();
        chatSession.clear(); // the chat ends with the login
        return ResponseEntity.noContent().build();
    }
}
