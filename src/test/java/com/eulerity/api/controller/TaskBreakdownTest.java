package com.eulerity.api.controller;

import com.eulerity.api.model.BreakdownResponse;
import com.eulerity.api.model.Subtask;
import com.eulerity.api.model.Task;
import com.eulerity.api.repository.TaskRepository;
import com.eulerity.api.service.AIService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = WebEnvironment.MOCK)
@AutoConfigureMockMvc
class TaskBreakdownTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @MockitoBean
    private AIService aiService;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
    }

    @Test
    void breakdown_existingTask_returns200WithSubtasks() throws Exception {
        Task saved = taskRepository.save(buildTask("Migrate database schema"));

        Subtask s1 = subtask("Audit existing tables", "Review all current table structures and relationships.");
        Subtask s2 = subtask("Write migration scripts", "Create SQL scripts for each schema change.");
        Subtask s3 = subtask("Test rollback procedure", "Verify each migration can be safely reversed.");
        BreakdownResponse canned = new BreakdownResponse(saved.getId(), saved.getTitle(), List.of(s1, s2, s3));

        when(aiService.breakdown(any(Task.class))).thenReturn(canned);

        mockMvc.perform(post("/tasks/" + saved.getId() + "/breakdown"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taskId").value(saved.getId()))
                .andExpect(jsonPath("$.taskTitle").value("Migrate database schema"))
                .andExpect(jsonPath("$.subtasks", hasSize(3)))
                .andExpect(jsonPath("$.subtasks[0].title").value("Audit existing tables"));
    }

    @Test
    void breakdown_missingTask_returns404() throws Exception {
        mockMvc.perform(post("/tasks/9999/breakdown"))
                .andExpect(status().isNotFound());
    }

    private Task buildTask(String title) {
        Task t = new Task();
        t.setTitle(title);
        return t;
    }

    private Subtask subtask(String title, String description) {
        Subtask s = new Subtask();
        s.setTitle(title);
        s.setDescription(description);
        return s;
    }
}
