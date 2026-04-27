package com.eulerity.api.model;

import java.util.List;

public class BreakdownResponse {
    private Long taskId;
    private String taskTitle;
    private List<Subtask> subtasks;

    public BreakdownResponse(Long taskId, String taskTitle, List<Subtask> subtasks) {
        this.taskId = taskId;
        this.taskTitle = taskTitle;
        this.subtasks = subtasks;
    }

    public Long getTaskId() { return taskId; }
    public String getTaskTitle() { return taskTitle; }
    public List<Subtask> getSubtasks() { return subtasks; }
}
