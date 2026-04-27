package com.eulerity.api.service;

import com.eulerity.api.exception.TaskNotFoundException;
import com.eulerity.api.model.Task;
import com.eulerity.api.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Task createTask(Task task) {
        return taskRepository.save(task);
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    public Task updateTask(Long id, Task details) {
        Task task = getTaskById(id);
        task.setTitle(details.getTitle());
        task.setDescription(details.getDescription());
        task.setDueDate(details.getDueDate());
        task.setPriority(details.getPriority());
        task.setStatus(details.getStatus());
        return taskRepository.save(task);
    }

    public void deleteTask(Long id) {
        taskRepository.delete(getTaskById(id));
    }
}
