package com.example.practica_hacktn1.controller;

import com.example.practica_hacktn1.dto.AuthResponse;
import com.example.practica_hacktn1.dto.LoginRequest;
import com.example.practica_hacktn1.dto.RegisterRequest;
import com.example.practica_hacktn1.model.User;
import com.example.practica_hacktn1.repository.UserRepository;
import com.example.practica_hacktn1.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;
    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        // Validación: BRANCH requiere sucursal[cite: 1]
        if ("BRANCH".equals(request.getRole()) && (request.getBranch() == null || request.getBranch().isEmpty())) {
            return ResponseEntity.badRequest().body("Error: BRANCH requiere sucursal");
        }
        User user = authService.register(request);
        return ResponseEntity.status(201).body(user);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        String token = authService.authenticate(request);
        User user = userRepository.findByUsername(request.getUsername()).orElseThrow();
        // Respondemos con el token y 1 hora (3600 seg) de expiración[cite: 1]
        return ResponseEntity.ok(new AuthResponse(token, user.getRole(), user.getBranch(), 3600));
    }
}
