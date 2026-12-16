package com.example.taskflow_backend.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponseDTO {
    private Long taskId;
    private String title;
    private String description;
    private String status;
    private Long userId;
    private LocalDateTime createdAt;
    private String userName;

}

// to send clean response of the task