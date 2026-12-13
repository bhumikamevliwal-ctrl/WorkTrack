package com.pms.model;

/**
 * Model Class: Requirement
 * Demonstrates: Encapsulation & Domain Modeling (Course Syllabus Unit 1)
 */
public class Requirement {

    private int requirementId;
    private int projectId;
    private String title;
    private String description;
    private String priority;
    private String acceptanceCriteria;

    public Requirement() {
    }

    public Requirement(int requirementId, int projectId, String title, String description, String priority, String acceptanceCriteria) {
        this.requirementId = requirementId;
        this.projectId = projectId;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.acceptanceCriteria = acceptanceCriteria;
    }

    // Getters and Setters
    public int getRequirementId() {
        return requirementId;
    }

    public void setRequirementId(int requirementId) {
        this.requirementId = requirementId;
    }

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getAcceptanceCriteria() {
        return acceptanceCriteria;
    }

    public void setAcceptanceCriteria(String acceptanceCriteria) {
        this.acceptanceCriteria = acceptanceCriteria;
    }

    @Override
    public String toString() {
        return String.format("Requirement [ID: %d | Project: %d | Title: %s | Priority: %s | Acceptance: %s]",
                             requirementId, projectId, title, priority, acceptanceCriteria);
    }
}
