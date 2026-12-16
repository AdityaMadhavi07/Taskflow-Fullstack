package com.example.taskflow_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TaskRequestDTO {

    @NotBlank(message = "The Task title can't be blank")
    private String title;

    private String description;

    @NotBlank(message = "this is mandatory- (todo, in_progress, done)")
    private String status;

    @NotNull(message = "User ID is mandatory so the task can be assigned to a User")
    private Long userId;
}

// to Create or Update new Task