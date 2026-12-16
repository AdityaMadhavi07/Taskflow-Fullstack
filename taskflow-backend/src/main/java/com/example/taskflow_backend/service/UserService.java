package com.example.taskflow_backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.taskflow_backend.dto.UserRequestDTO;
import com.example.taskflow_backend.dto.UserResponseDTO;
import com.example.taskflow_backend.entity.User;
import com.example.taskflow_backend.exception.DuplicateResourceException;
import com.example.taskflow_backend.exception.ResourceNotFoundException;
import com.example.taskflow_backend.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service // tells spring that this is business logic class
@RequiredArgsConstructor // makes constructor for final fields
@Slf4j // provides Log Object so we can use proper errors instead of syst
public class UserService {

    // final makes dependency stays safe and constructor injection is used
    private final UserRepository userRepository;

    // 1. create User
    @Transactional // ensures that db-op stays safe + automatic
    public UserResponseDTO createUser(UserRequestDTO requestDTO) {
        log.info("Creating new user with email: {}", requestDTO.getEmail());

        // business rule: to check if email is already present in the DB
        if (userRepository.existsByEmail(requestDTO.getEmail())) {
            log.error("Duplicate email found:{}", requestDTO.getEmail());
            // creating custom exception which will later be catched by globalException
            // handler
            throw new DuplicateResourceException(
                    "Email already exists: " + requestDTO.getEmail());
        }

        // remove data from DTO and add to entity object to save the DB
        User user = new User();
        user.setName(requestDTO.getName());
        user.setEmail(requestDTO.getEmail());

        // save entity in PostgreSql/H2
        User savedUser = userRepository.save(user);
        log.info("User created Successfully with ID: {}", savedUser.getId());

        // convert the saved user to ResponseDTO and return
        return mapToResponseDTO(savedUser);

    }

    // 2. get all users using java-8 streams
    public List<UserResponseDTO> getAllUsers() {
        log.info("Fetching all users from the Database");

        return userRepository.findAll() // gives list of Users
                .stream() // this will pass each user through mapToResponseDTO
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList()); // re-create List<UserResponseDTO>

    }

    // 3.get user by ID using java8 optional
    public UserResponseDTO getUserById(Long id) {
        log.info("fetching the user with id: {}", id);

        User user = userRepository.findById(id) // findById() gives Optional<user> if user not found exception is thrown
                .orElseThrow(
                        () -> new ResourceNotFoundException("User not found with ID: " + id));

        return mapToResponseDTO(user);
    }

    // 4. delete user by ID
    @Transactional // ensures that op happens safely and cleanly
    public void deleteUser(Long id) {
        // 1. check if user exists in DB
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }

        // 2. delete user if found
        userRepository.deleteById(id);
    }

    // Helper method: logic to convert entity into a ResponseDTO
    private UserResponseDTO mapToResponseDTO(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail());
    }

}
