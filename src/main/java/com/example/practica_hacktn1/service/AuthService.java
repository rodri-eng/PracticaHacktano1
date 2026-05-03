package com.example.practica_hacktn1.service;

import org.springframework.stereotype.Service;
import com.example.practica_hacktn1.dto.LoginRequest;
import com.example.practica_hacktn1.dto.RegisterRequest;
import com.example.practica_hacktn1.model.User;
import com.example.practica_hacktn1.repository.UserRepository;
import com.example.practica_hacktn1.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class AuthService {
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;
    @Autowired private AuthenticationManager authenticationManager;

    public User register(RegisterRequest request) {
        // 1. Validación de Username: 3-30 caracteres, alfanumérico + _ y .
        if (request.getUsername() == null || !request.getUsername().matches("^[a-zA-Z0-9._]{3,30}$")) {
            throw new RuntimeException("Username inválido: debe tener entre 3 y 30 caracteres alfanuméricos.");
        }

        // 2. Validación de Email: formato válido
        if (request.getEmail() == null || !request.getEmail().contains("@")) {
            throw new RuntimeException("Email inválido.");
        }

        // 3. Validación de Password: mínimo 8 caracteres
        if (request.getPassword() == null || request.getPassword().length() < 8) {
            throw new RuntimeException("El password debe tener al menos 8 caracteres.");
        }

        // 4. Validación de Role y Branch (Regla de negocio crítica)
        if ("BRANCH".equals(request.getRole())) {
            if (request.getBranch() == null || request.getBranch().isEmpty()) {
                throw new RuntimeException("La sucursal (branch) es obligatoria para usuarios BRANCH.");
            }
        } else if ("CENTRAL".equals(request.getRole())) {
            request.setBranch(null); // Aseguramos que sea null si es CENTRAL
        } else {
            throw new RuntimeException("El rol debe ser CENTRAL o BRANCH.");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setBranch(request.getBranch());

        return userRepository.save(user);
    }

    public String authenticate(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        User user = userRepository.findByUsername(request.getUsername()).orElseThrow();
        return jwtService.generateToken(user.getUsername(), user.getRole());
    }
}