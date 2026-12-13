package com.pms.model;

/**
 * Model Class: Project
 * Demonstrates: Encapsulation & Domain Modeling (Course Syllabus Unit 1)
 */
public class Project {

    private int projectId;
    private String projectName;
    private String description;
    private int managerId;

    public Project() {
    }

    public Project(int projectId, String projectName, String description, int managerId) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.description = description;
        this.managerId = managerId;
    }

    // Getters and Setters
    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getManagerId() {
        return managerId;
    }

    public void setManagerId(int managerId) {
        this.managerId = managerId;
    }

    @Override
    public String toString() {
        return String.format("Project [ID: %d | Name: %s | Manager ID: %d | Description: %s]",
                             projectId, projectName, managerId, description);
    }
}
