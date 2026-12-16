package com.example.taskflow_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.taskflow_backend.dto.UserRequestDTO;
import com.example.taskflow_backend.dto.UserResponseDTO;
import com.example.taskflow_backend.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController // this class will handle the Rest Apis and return JSON
@RequestMapping("/api/users") // all URLs will start from /api/users
@RequiredArgsConstructor // creates constructor injection for final userService
// @CrossOrigin(origins = "*") // gives permission to React Frontend to make an
// API call(any port/domain)
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class UserController {

    private final UserService userService; // interface of Service layer

    // 1. CREATE USER (POST /api/users)
    // @Valid: this checks the @NotBlank and @Email rules
    // @RequestBody: converts the incoming JSON to UserRequestDTO object
    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserRequestDTO requestDTO) {
        UserResponseDTO createdUser = userService.createUser(requestDTO);

        // send an http status code on creating a new resource
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }

    // 2. GET ALL USERS (GET /api/users)
    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
        // ResponseEntity.ok() - return list with response 200 OK
        return ResponseEntity.ok(userService.getAllUsers());
    }

    // 3. GET USER BY ID (GET /api/users/{id})
    // @PathVariable: this will convert the ID in URL to Java Variable id
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Long id) {

        return ResponseEntity.ok(userService.getUserById(id));
    }

    // 4. DELETE USER BY ID (DELETE /api/users/{id})
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);

        return ResponseEntity.ok("User deleted successfully with ID: " + id);
    }

}
