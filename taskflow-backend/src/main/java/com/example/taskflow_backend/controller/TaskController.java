package com.example.taskflow_backend.controller;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.taskflow_backend.dto.TaskRequestDTO;
import com.example.taskflow_backend.dto.TaskResponseDTO;
import com.example.taskflow_backend.service.TaskService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController // for JSON responses
@RequestMapping("/api/tasks") // base URL for all task endpoints
@RequiredArgsConstructor // constructor injection
// @CrossOrigin(origins = "*") // enable CORS for integration with React
// Frontend
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class TaskController {

    private final TaskService taskService;

    // 1. Create Task (POST /api/tasks)
    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(@Valid @RequestBody TaskRequestDTO requestDTO) {
        TaskResponseDTO createdTask = taskService.createTask(requestDTO);

        return new ResponseEntity<>(createdTask, HttpStatus.CREATED);
    }

    // 2. Get all task with pagination and Sorting
    // eg URL: GET /api/tasks?page=0&size=5&sortBy=createdAt&sortDir=desc
    // @RequestParam: reads query parameters from the URL, uses default values if
    // nothing is sent
    @GetMapping
    public ResponseEntity<Page<TaskResponseDTO>> getAllTasks(
            @RequestParam(defaultValue = "0") int page, // which page
            @RequestParam(defaultValue = "10") int size, // number of task in each page
            @RequestParam(defaultValue = "createdAt") String sortBy, // sort from which field
            @RequestParam(defaultValue = "desc") String sortDir // asc or desc
    ) {

        // deciding Sorting direction(desc or asc)
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        // pageRequest must create an Object that combines page number, size and sort
        Pageable pageable = PageRequest.of(page, size, sort);

        // bring paginated result from the service and return 200OK
        return ResponseEntity.ok(taskService.getAllTasks(pageable));

    }

    // 3. get task by UserID (GET /api/tasks/user/{userID})
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TaskResponseDTO>> getTaskByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(taskService.getTasksByUSerId(userId));
    }

    // 4. update task status (PATCH /api/tasks/{id}/status?status=DONE)
    // We use PATCH as we willl update only its Status not the whole task
    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponseDTO> updateTaskStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        return ResponseEntity.ok(taskService.updateTaskStatus(id, status));
    }

    // 5. delete task (DELETE /api/taks/{id})
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);

        return ResponseEntity.ok("Task deleted Successfully with ID: " + id);
    }

}
