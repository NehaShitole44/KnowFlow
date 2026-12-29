package com.knowflow.knowflow.controller;

import com.knowflow.knowflow.entity.User;
import com.knowflow.knowflow.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.http.HttpStatus;


import java.util.Map;
import java.util.Collections;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final UserService userService;

    private final HttpSessionSecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public Map<String, Object> register(
            @RequestBody Map<String, String> request) {

        User user = userService.registerUser(
                request.get("name"),
                request.get("email"),
                request.get("password")
        );

        return Map.of(
                "message", "Registration successful!",
                "id", user.getId(),
                "name", user.getName(),
                "email", user.getEmail()
        );
    }

    @PostMapping("/login")
    public Map<String, Object> login(
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        User user = userService.loginUser(
                request.get("email"),
                request.get("password")
        );

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        user.getEmail(),
                        null,
                        Collections.emptyList()
                );

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);

        securityContextRepository.saveContext(
                context,
                httpRequest,
                httpResponse
        );

        HttpSession session = httpRequest.getSession();
        session.setAttribute("userId", user.getId());

        return Map.of(
                "message", "Login successful!",
                "id", user.getId(),
                "name", user.getName(),
                "email", user.getEmail()
        );
    }

    @PostMapping("/logout")
    public Map<String, String> logout(HttpSession session) {

        SecurityContextHolder.clearContext();
        session.invalidate();

        return Map.of(
                "message", "Logout successful!"
        );
    }
    @GetMapping("/me")
public Map<String, Object> getCurrentUser(HttpSession session) {

    Long userId = (Long) session.getAttribute("userId");

    if (userId == null) {
        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "User is not logged in!"
        );
    }

    User user = userService.getUserById(userId);

    return Map.of(
            "id", user.getId(),
            "name", user.getName(),
            "email", user.getEmail()
    );
}
}