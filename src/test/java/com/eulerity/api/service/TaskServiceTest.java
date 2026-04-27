package com.eulerity.api.service;

import com.eulerity.api.exception.TaskNotFoundException;
import com.eulerity.api.model.Priority;
import com.eulerity.api.model.Status;
import com.eulerity.api.model.Task;
import com.eulerity.api.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private Task sampleTask() {
        Task t = new Task();
        t.setId(1L);
        t.setTitle("Test task");
        t.setDescription("desc");
        t.setDueDate(LocalDate.of(2026, 12, 31));
        t.setPriority(Priority.MEDIUM);
        t.setStatus(Status.TODO);
        return t;
    }

    @Test
    void createTask_savesAndReturnsTask() {
        Task task = sampleTask();
        when(taskRepository.save(task)).thenReturn(task);

        Task result = taskService.createTask(task);

        assertThat(result).isEqualTo(task);
        verify(taskRepository).save(task);
    }

    @Test
    void getAllTasks_returnsAll() {
        List<Task> tasks = List.of(sampleTask(), sampleTask());
        when(taskRepository.findAll()).thenReturn(tasks);

        List<Task> result = taskService.getAllTasks();

        assertThat(result).hasSize(2);
        verify(taskRepository).findAll();
    }

    @Test
    void getTaskById_returnsTask() {
        Task task = sampleTask();
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        Task result = taskService.getTaskById(1L);

        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void getTaskById_throwsWhenNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTaskById(99L))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void updateTask_updatesAndReturnsTask() {
        Task existing = sampleTask();
        Task details = new Task();
        details.setTitle("Updated");
        details.setDescription("new desc");
        details.setDueDate(LocalDate.of(2027, 1, 1));
        details.setPriority(Priority.HIGH);
        details.setStatus(Status.IN_PROGRESS);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(taskRepository.save(existing)).thenReturn(existing);

        Task result = taskService.updateTask(1L, details);

        assertThat(result.getTitle()).isEqualTo("Updated");
        assertThat(result.getStatus()).isEqualTo(Status.IN_PROGRESS);
        verify(taskRepository).save(existing);
    }

    @Test
    void deleteTask_deletesById() {
        Task task = sampleTask();
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskService.deleteTask(1L);

        verify(taskRepository).delete(task);
    }
}
