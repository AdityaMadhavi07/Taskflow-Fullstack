package com.example.taskflow_backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.example.taskflow_backend.entity.User;
import com.example.taskflow_backend.repository.UserRepository;

class AiAgentServiceTest {

    private AiAgentService service;
    private MockRestServiceServer server;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        UserRepository users = mock(UserRepository.class);
        when(users.findByEmail("user@example.test")).thenReturn(Optional.of(new User()));
        service = new AiAgentService(mock(TaskService.class), users, builder);
        ReflectionTestUtils.setField(service, "aiApiKey", "test-key");
    }

    @Test
    void returnsTheExternalReply() {
        server.expect(requestTo("https://api.openai.com/v1/chat/completions"))
                .andExpect(header("Authorization", "Bearer test-key"))
                .andRespond(withSuccess(
                        "{\"choices\":[{\"message\":{\"content\":\"Hello\"}}]}", MediaType.APPLICATION_JSON));

        assertEquals("Hello", service.processUserPrompt("hello", "user@example.test").get("reply"));
        server.verify();
    }

    @Test
    void reportsAnExternalRequestFailure() {
        server.expect(requestTo("https://api.openai.com/v1/chat/completions"))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        assertThrows(IllegalStateException.class,
                () -> service.processUserPrompt("hello", "user@example.test"));
        server.verify();
    }

    @Test
    void rejectsAnInvalidExternalReply() {
        server.expect(requestTo("https://api.openai.com/v1/chat/completions"))
                .andRespond(withSuccess("{\"choices\":[]}", MediaType.APPLICATION_JSON));

        assertThrows(IllegalStateException.class,
                () -> service.processUserPrompt("hello", "user@example.test"));
        server.verify();
    }
}
