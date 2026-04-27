package com.eulerity.api.controller;

import com.eulerity.api.model.Priority;
import com.eulerity.api.model.Status;
import com.eulerity.api.model.Task;
import com.eulerity.api.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import tools.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
    }

    private Task buildTask(String title) {
        Task t = new Task();
        t.setTitle(title);
        t.setDescription("desc");
        t.setDueDate(LocalDate.of(2026, 12, 31));
        t.setPriority(Priority.MEDIUM);
        t.setStatus(Status.TODO);
        return t;
    }

    @Test
    void createTask_returns201WithBody() throws Exception {
        Task payload = buildTask("Integration task");

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.title").value("Integration task"));
    }

    @Test
    void getAllTasks_returns200WithList() throws Exception {
        taskRepository.save(buildTask("Task A"));
        taskRepository.save(buildTask("Task B"));

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void getTaskById_existingId_returns200() throws Exception {
        Task saved = taskRepository.save(buildTask("Fetch me"));

        mockMvc.perform(get("/tasks/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Fetch me"));
    }

    @Test
    void getTaskById_missingId_returns404() throws Exception {
        mockMvc.perform(get("/tasks/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateTask_existingId_returns200Updated() throws Exception {
        Task saved = taskRepository.save(buildTask("Original"));
        Task update = buildTask("Updated");
        update.setStatus(Status.DONE);

        mockMvc.perform(put("/tasks/" + saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"))
                .andExpect(jsonPath("$.status").value("DONE"));
    }

    @Test
    void updateTask_missingId_returns404() throws Exception {
        Task update = buildTask("Ghost");

        mockMvc.perform(put("/tasks/9999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteTask_existingId_returns204() throws Exception {
        Task saved = taskRepository.save(buildTask("To delete"));

        mockMvc.perform(delete("/tasks/" + saved.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/tasks/" + saved.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteTask_missingId_returns404() throws Exception {
        mockMvc.perform(delete("/tasks/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createTask_missingTitle_returns400() throws Exception {
        Task invalid = new Task();

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }
}
