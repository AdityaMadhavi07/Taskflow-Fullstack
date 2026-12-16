package com.example.taskflow_backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.example.taskflow_backend.dto.TaskRequestDTO;
import com.example.taskflow_backend.dto.TaskResponseDTO;
import com.example.taskflow_backend.entity.Task;
import com.example.taskflow_backend.entity.User;
import com.example.taskflow_backend.exception.ResourceNotFoundException;
import com.example.taskflow_backend.repository.TaskRepository;
import com.example.taskflow_backend.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskService {

    // injecting both repo through constructor injection
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    // 1. Create Task - linking task with existing user
    @Transactional
    public TaskResponseDTO createTask(TaskRequestDTO requestDTO) {
        log.info("Creating Task:'{}' for user ID: {}",
                requestDTO.getTitle(), requestDTO.getUserId());

        // check if the user assigned for the task exists or not
        User user = userRepository.findById(requestDTO.getUserId())
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "Cannot assign Task. User not found with ID: " + requestDTO.getUserId()));

        // creating new Task entity and setting user Object
        Task task = new Task();
        task.setTitle(requestDTO.getTitle());
        task.setDescription(requestDTO.getDescription());
        task.setStatus(requestDTO.getStatus().toUpperCase()); // todo -> "TODO"
        task.setUser(user);

        Task savedTask = taskRepository.save(task);
        return mapToResponseDTO(savedTask);
    }

    // 2. get all tasks with Pagination and Sorting
    public Page<TaskResponseDTO> getAllTasks(Pageable pageable) {
        log.info("Fetching tasks page: {}, size: {}",
                pageable.getPageNumber(), pageable.getPageSize());

        // page<Task> has its own .map() method that converts into DTO
        return taskRepository.findAll(pageable)
                .map(this::mapToResponseDTO);
    }

    // 3. get tasks by Specific UserID
    public List<TaskResponseDTO> getTasksByUSerId(Long userId) {
        // verify if the user exists
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("user not found with ID: " + userId);
        }

        return taskRepository.findByUserId(userId).stream().map(this::mapToResponseDTO).collect(Collectors.toList());
    }

    // 4. Update task status or details
    @Transactional
    public TaskResponseDTO updateTask(Long taskId, TaskRequestDTO requestDTO) {
        Task existingTask = taskRepository.findById(taskId)
                .orElseThrow(
                        () -> new ResourceNotFoundException("task not found with ID: " + taskId));

        existingTask.setTitle(requestDTO.getTitle());
        existingTask.setDescription(requestDTO.getDescription());
        existingTask.setStatus(requestDTO.getStatus().toUpperCase());

        // dirty checking + save will update the DB
        Task updatedTask = taskRepository.save(existingTask);
        return mapToResponseDTO(updatedTask);
    }

    @Transactional
    public TaskResponseDTO updateTaskStatus(Long taskId, String status) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Task not found with ID: " + taskId));

        task.setStatus(status);
        Task updatedTask = taskRepository.save(task);
        updatedTask.setStatus(status.toUpperCase());

        return mapToResponseDTO(updatedTask);

    }

    // 5. delete task
    @Transactional
    public void deleteTask(Long taskId) {
        if (!taskRepository.existsById(taskId)) {
            throw new ResourceNotFoundException("Task not found with ID: " + taskId);
        }
        taskRepository.deleteById(taskId);
        log.info("Deleted task with ID: {}", taskId);

    }

    // Helper method: task entity -> TaskResponseDTO -avoids infinite JSON recursion
    private TaskResponseDTO mapToResponseDTO(Task task) {
        return new TaskResponseDTO(
                task.getTaskId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getUser().getId(),
                task.getCreatedAt(),
                task.getUser().getName());
    }

}
