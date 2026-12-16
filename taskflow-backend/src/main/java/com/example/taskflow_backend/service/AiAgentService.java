package com.example.taskflow_backend.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.example.taskflow_backend.dto.TaskRequestDTO;
import com.example.taskflow_backend.dto.TaskResponseDTO;
import com.example.taskflow_backend.entity.User;
import com.example.taskflow_backend.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AiAgentService {

    private final TaskService taskService;
    private final UserRepository userRepository;
    private final RestClient.Builder restClientBuilder;

    @Value("${ai.api.key:}")
    private String aiApiKey;

    @Autowired
    public AiAgentService(TaskService taskService, UserRepository userRepository) {
        this(taskService, userRepository, RestClient.builder());
    }

    AiAgentService(TaskService taskService, UserRepository userRepository, RestClient.Builder restClientBuilder) {
        this.taskService = taskService;
        this.userRepository = userRepository;
        this.restClientBuilder = restClientBuilder;
    }

    // Handle a prompt on behalf of the signed-in user.
    public Map<String, Object> processUserPrompt(String prompt, String userEmail) {
        log.info("AI agent received a prompt");

        // Find the user so new tasks and summaries use the correct account.
        User user = userRepository.findByEmail(userEmail).orElseThrow(
                () -> new RuntimeException("User not found"));

        String lowerPrompt = prompt.toLowerCase();

        // Create a task when the prompt starts with a supported command.
        if (lowerPrompt.startsWith("create task:") || lowerPrompt.startsWith("add task:")) {

            String taskTitle = prompt.substring(prompt.indexOf(":") + 1).trim();

            // Use TODO unless the prompt asks for another status.
            String status = "TODO";
            if (lowerPrompt.contains("in progress") || lowerPrompt.contains("in_progress")) {
                status = "IN_PROGRESS";
            } else if (lowerPrompt.contains("done") || lowerPrompt.contains("completed")) {
                status = "DONE";
            }

            TaskRequestDTO newTask = new TaskRequestDTO();
            newTask.setTitle(taskTitle);
            newTask.setDescription("Created automatically by Ai-Taskflow agent");
            newTask.setStatus(status);
            newTask.setUserId(user.getId());

            TaskResponseDTO savedTask = taskService.createTask(newTask);

            return Map.of(
                    "reply",
                    "Done! I have created a new task for you: " + savedTask.getTitle() + "' (Status: "
                            + savedTask.getStatus() + ")",
                    "actionTaken", "TASK_CREATED",
                    "data", savedTask);
        }

        // Summarize only the signed-in user's tasks.
        if (lowerPrompt.contains("summary") || lowerPrompt.contains("status") || lowerPrompt.contains("report")) {
            List<TaskResponseDTO> allTasks = taskService.getTasksByUSerId(user.getId());

            // Count tasks in each status.
            long todoCount = allTasks.stream().filter(
                    t -> "TODO".equalsIgnoreCase(t.getStatus())).count();
            long inProgressCount = allTasks.stream().filter(
                    t -> "IN_PROGRESS".equalsIgnoreCase(t.getStatus())).count();
            long doneCount = allTasks.stream().filter(
                    t -> "DONE".equalsIgnoreCase(t.getStatus())).count();

            String summaryReply = String.format(
                    "Taskflow Summary for %s: \n Total Tasks: %d \n TODO: %d | IN_PROGRESS: %d | DONE: %d",
                    user.getName(), allTasks.size(), todoCount, inProgressCount, doneCount);

            return Map.of("reply", summaryReply, "actionTaken", "TASK_SUMMARY");
        }

        // Other prompts go to the external service only when an API key is configured.
        if (aiApiKey != null && !aiApiKey.isBlank()) {
            String llmResponse = callExternalLlm(prompt);
            return Map.of("reply", llmResponse, "actionTaken", "LLM_CHAT");
        }

        return Map.of(
                "reply", "Try 'create task: <title>' or 'summary'.",
                "actionTaken", "NO_ACTION");
    }

    // Send the prompt to the external service and read its first reply.
    private String callExternalLlm(String prompt) {
        Map<?, ?> response;
        try {
            response = restClientBuilder.build().post()
                    .uri("https://api.openai.com/v1/chat/completions")
                    .header("Authorization", "Bearer " + aiApiKey)
                    .header("Content-Type", "application/json")
                    .body(Map.of(
                            "model", "gpt-4o-mini", "messages", List.of(Map.of("role", "user", "content", prompt))))
                    .retrieve().body(Map.class);
        } catch (RestClientException e) {
            log.error("External AI service request failed");
            throw new IllegalStateException("External AI service request failed", e);
        }

        // Reject missing or malformed replies instead of reporting a successful chat.
        if (response == null
                || !(response.get("choices") instanceof List<?> choices)
                || choices.isEmpty()
                || !(choices.get(0) instanceof Map<?, ?> choice)
                || !(choice.get("message") instanceof Map<?, ?> message)
                || !(message.get("content") instanceof String content)
                || content.isBlank()) {
            throw new IllegalStateException("External AI service returned an invalid response");
        }
        return content;
    }

}