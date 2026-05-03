package com.example.practica_hacktn1.service;

import com.example.practica_hacktn1.dto.AuthResponse;
import com.example.practica_hacktn1.dto.LoginRequest;
import com.example.practica_hacktn1.dto.RegisterRequest;
import com.example.practica_hacktn1.dto.UserResponse;
import com.example.practica_hacktn1.model.User;
import com.example.practica_hacktn1.repository.UserRepository;
import com.example.practica_hacktn1.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public UserResponse register(RegisterRequest request) {
        validateRegisterRequest(request);

        String role = request.getRole().trim().toUpperCase();
        String branch = request.getBranch();

        if ("CENTRAL".equals(role)) {
            branch = null;
        }

        if ("BRANCH".equals(role)) {
            branch = branch.trim();
        }

        User user = new User();
        user.setUsername(request.getUsername().trim());
        user.setEmail(request.getEmail().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);
        user.setBranch(branch);

        User savedUser = userRepository.save(user);

        return UserResponse.fromUser(savedUser);
    }

    public AuthResponse login(LoginRequest request) {
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El username es obligatorio.");
        }

        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El password es obligatorio.");
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );
        } catch (BadCredentialsException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas.");
        }

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado."
                ));

        String token = jwtService.generateToken(
                user.getUsername(),
                user.getRole(),
                user.getBranch()
        );

        return new AuthResponse(
                token,
                jwtService.getExpirationTimeSeconds(),
                user.getRole(),
                user.getBranch()
        );
    }

    private void validateRegisterRequest(RegisterRequest request) {
        if (request.getUsername() == null ||
                !request.getUsername().matches("^[a-zA-Z0-9._]{3,30}$")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Username inválido. Debe tener entre 3 y 30 caracteres y solo puede contener letras, números, punto y guion bajo."
            );
        }

        if (request.getEmail() == null ||
                !request.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email inválido."
            );
        }

        if (request.getPassword() == null || request.getPassword().length() < 8) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El password debe tener al menos 8 caracteres."
            );
        }

        if (request.getRole() == null || request.getRole().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El role es obligatorio."
            );
        }

        String role = request.getRole().trim().toUpperCase();

        if (!role.equals("CENTRAL") && !role.equals("BRANCH")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El role debe ser CENTRAL o BRANCH."
            );
        }

        if (role.equals("BRANCH") &&
                (request.getBranch() == null || request.getBranch().isBlank())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La sucursal es obligatoria para usuarios BRANCH."
            );
        }

        if (userRepository.existsByUsername(request.getUsername().trim())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El username ya existe."
            );
        }

        if (userRepository.existsByEmail(request.getEmail().trim())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El email ya existe."
            );
        }
    }
}