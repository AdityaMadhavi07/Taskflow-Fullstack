package com.example.taskflow_backend.controller;

import java.security.Principal;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.taskflow_backend.service.AiAgentService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AiAgentController {

    private final AiAgentService aiAgentService;

    // principal: Spring Security automatically injects email of user from jwt token
    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chatWithAgent(
            @RequestBody Map<String, String> payload,
            Principal principal) {

        String prompt = payload.getOrDefault("prompt", "");
        // principal.getName() this will return us the inner email of JWT token
        String userEmail = principal.getName();

        return ResponseEntity.ok(aiAgentService.processUserPrompt(prompt, userEmail));
    }

}
