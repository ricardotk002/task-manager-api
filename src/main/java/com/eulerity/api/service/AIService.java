package com.eulerity.api.service;

import com.eulerity.api.model.BreakdownResponse;
import com.eulerity.api.model.Subtask;
import com.eulerity.api.model.Task;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class AIService {

    private static final String SYSTEM_PROMPT =
            "You are a task planning assistant. Given a task, suggest up to 3 concrete, " +
            "actionable subtasks. Respond only with valid JSON in this exact format: " +
            "{\"subtasks\":[{\"title\":\"...\",\"description\":\"...\"}]}. " +
            "Each title must be short (under 10 words). Each description must be one sentence.";

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public AIService(@Value("${openai.api.key:}") String apiKey, ObjectMapper objectMapper) {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.openai.com/v1")
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .build();
        this.objectMapper = objectMapper;
    }

    public BreakdownResponse breakdown(Task task) {
        String userPrompt = String.format(
                "Task: %s\nDescription: %s\nPriority: %s\n\nBreak this into at most 3 subtasks.",
                task.getTitle(),
                task.getDescription() != null ? task.getDescription() : "none",
                task.getPriority() != null ? task.getPriority().name() : "unspecified"
        );

        Map<String, Object> body = Map.of(
                "model", "gpt-4o",
                "response_format", Map.of("type", "json_object"),
                "messages", List.of(
                        Map.of("role", "system", "content", SYSTEM_PROMPT),
                        Map.of("role", "user",   "content", userPrompt)
                )
        );

        String raw = restClient.post()
                .uri("/chat/completions")
                .body(body)
                .retrieve()
                .body(String.class);

        try {
            JsonNode root    = objectMapper.readTree(raw);
            String content   = root.at("/choices/0/message/content").asText();
            JsonNode parsed  = objectMapper.readTree(content);
            Subtask[] items  = objectMapper.treeToValue(parsed.get("subtasks"), Subtask[].class);
            List<Subtask> subtasks = items != null ? Arrays.asList(items) : List.of();
            return new BreakdownResponse(task.getId(), task.getTitle(), subtasks);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse AI response", e);
        }
    }
}
