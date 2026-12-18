package com.example.taskflow_backend.controller;

import com.example.taskflow_backend.entity.User;
import com.example.taskflow_backend.exception.DuplicateResourceException;
import com.example.taskflow_backend.repository.UserRepository;
import com.example.taskflow_backend.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth") // Public auth endpoints
@RequiredArgsConstructor
@CrossOrigin(origins = "http://51.20.3.145:5173")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    // 1. REGISTER API (POST /api/auth/register)
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already registered: " + email);
        }

        User user = new User();
        user.setName(request.get("name"));
        user.setEmail(email);
        // Plain password ko BCrypt hash mein convert karke save kar rahe hain
        user.setPassword(passwordEncoder.encode(request.get("password")));
        // Default role ROLE_USER set kar rahe hain
        user.setRole(request.getOrDefault("role", "ROLE_USER"));

        userRepository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "User registered successfully!"));
    }

    // 2. LOGIN API (POST /api/auth/login) -> Returns JWT Token
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");

        // Spring Security se email aur password verify karwa rahe hain (galat hone par
        // BadCredentialsException aayegi)
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));

        // Valid user ka data nikal kar JWT token generate karein
        User user = userRepository.findByEmail(email).orElseThrow();
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());

        // Frontend ko Token, User ID, Name, aur Role return karein
        return ResponseEntity.ok(Map.of(
                "token", token,
                "userId", user.getId(),
                "name", user.getName(),
                "role", user.getRole()));
    }
}
