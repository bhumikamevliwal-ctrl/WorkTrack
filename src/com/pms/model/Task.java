package com.pms.model;

/**
 * Model Class: Task
 * Demonstrates: Encapsulation & Domain Modeling (Course Syllabus Unit 1)
 */
public class Task {

    private int taskId;
    private int projectId;
    private String taskName;
    private String description;
    private int assignedTo;
    private String status;
    private int progress;

    public Task() {
    }

    public Task(int taskId, int projectId, String taskName, String description, int assignedTo, String status, int progress) {
        this.taskId = taskId;
        this.projectId = projectId;
        this.taskName = taskName;
        this.description = description;
        this.assignedTo = assignedTo;
        this.status = status;
        this.progress = progress;
    }

    // Getters and Setters
    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(int assignedTo) {
        this.assignedTo = assignedTo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    @Override
    public String toString() {
        return String.format("Task [ID: %d | Project: %d | Name: %s | Assigned To: %d | Status: %s | Progress: %d%%]",
                             taskId, projectId, taskName, assignedTo, status, progress);
    }
}
