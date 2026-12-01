/**
 * Code derived from starter code provided for a CSCI 6370 project developed by Dr. Sami Menik
 * 
 * Copyright (c) 2026 Sami Menik, PhD. All rights reserved.
 */

package uga.group2.cs6370.components;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import uga.group2.cs6370.services.UserService;

/**
 * This class intercepts requests that goes into controllers.
 * The intercepted requests are redirected to the login page if the
 * user is not logged in.
 * The intercepter is selectively applied to different URL patterns.
 * See WebConfig.java.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final UserService userService;

    @Autowired
    public AuthInterceptor(UserService userService) {
        this.userService = userService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
            HttpServletResponse response, Object handler) throws Exception {
        if (!userService.isAuthenticated()) {
            // Send 401 Unauthorized instead of redirecting so React can handle routing
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Unauthorized. Please log in.\"}");
            return false;
        }
        return true;
    }
}
