package com.example.taskflow_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data // generates getters,setters, toString, equals and hashCode
public class UserRequestDTO {

    @NotBlank(message = "Name can't be empty")
    @Size(min = 2, max = 50, message = "Name must be between 2-50 characters")
    private String name;

    @NotBlank(message = "Email is Mandatory")
    @Email(message = "Enter a Valid email format (eg - name@example.com)")
    private String email;
}

// client will send this while creating user
