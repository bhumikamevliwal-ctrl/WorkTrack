package com.pms.service;

import com.pms.exception.DatabaseOperationException;
import com.pms.model.Task;
import com.pms.utilities.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service Class: TaskService
 * Demonstrates:
 * - PreparedStatements for updates and queries (Unit 19)
 * - Input validation & Business rules (Unit 4)
 * - Result set processing & object mapping (Unit 20)
 * - Collections Framework (List & ArrayList) (Unit 5)
 */
public class TaskService {

    private final ProjectService projectService = new ProjectService();

    /**
     * Retrieves all tasks in the system.
     * @return List of all Task objects
     */
    public List<Task> getAllTasks() {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT task_id, project_id, task_name, description, assigned_to, status, progress " +
                     "FROM tasks ORDER BY task_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tasks.add(new Task(
                        rs.getInt("task_id"),
                        rs.getInt("project_id"),
                        rs.getString("task_name"),
                        rs.getString("description"),
                        rs.getInt("assigned_to"),
                        rs.getString("status"),
                        rs.getInt("progress")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error fetching all tasks: " + e.getMessage(), e);
        }
        return tasks;
    }

    /**
     * Retrieves all tasks assigned to a specific developer.
     * @param developerId Developer's User ID
     * @return List of Task objects assigned to the developer
     */
    public List<Task> getTasksByDeveloper(int developerId) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT task_id, project_id, task_name, description, assigned_to, status, progress " +
                     "FROM tasks WHERE assigned_to = ? ORDER BY task_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, developerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tasks.add(new Task(
                            rs.getInt("task_id"),
                            rs.getInt("project_id"),
                            rs.getString("task_name"),
                            rs.getString("description"),
                            rs.getInt("assigned_to"),
                            rs.getString("status"),
                            rs.getInt("progress")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error fetching developer tasks: " + e.getMessage(), e);
        }
        return tasks;
    }

    /**
     * Retrieves all tasks associated with a given project.
     * @param projectId Project ID
     * @return List of Task objects
     */
    public List<Task> getTasksByProject(int projectId) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT task_id, project_id, task_name, description, assigned_to, status, progress " +
                     "FROM tasks WHERE project_id = ? ORDER BY task_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tasks.add(new Task(
                            rs.getInt("task_id"),
                            rs.getInt("project_id"),
                            rs.getString("task_name"),
                            rs.getString("description"),
                            rs.getInt("assigned_to"),
                            rs.getString("status"),
                            rs.getInt("progress")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error fetching project tasks: " + e.getMessage(), e);
        }
        return tasks;
    }

    /**
     * Fetches details of a single task.
     * @param taskId Task ID
     * @return Task object or null if not found
     */
    public Task getTaskById(int taskId) {
        String sql = "SELECT task_id, project_id, task_name, description, assigned_to, status, progress " +
                     "FROM tasks WHERE task_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, taskId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Task(
                            rs.getInt("task_id"),
                            rs.getInt("project_id"),
                            rs.getString("task_name"),
                            rs.getString("description"),
                            rs.getInt("assigned_to"),
                            rs.getString("status"),
                            rs.getInt("progress")
                    );
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error fetching task by ID: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Updates the status of a task.
     * @param taskId Task ID
     * @param newStatus New status ('To Do', 'In Progress', 'Completed')
     * @return true if updated successfully
     */
    public boolean updateTaskStatus(int taskId, String newStatus) {
        String sql = "UPDATE tasks SET status = ? WHERE task_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setInt(2, taskId);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error updating task status: " + e.getMessage(), e);
        }
    }

    /**
     * Updates the progress percentage of a task.
     * @param taskId Task ID
     * @param progress Progress percentage (0 to 100)
     * @return true if updated successfully
     */
    public boolean updateTaskProgress(int taskId, int progress) {
        if (progress < 0 || progress > 100) {
            return false;
        }

        String sql = "UPDATE tasks SET progress = ? WHERE task_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, progress);
            ps.setInt(2, taskId);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error updating task progress: " + e.getMessage(), e);
        }
    }

    /**
     * Creates a new task assigned to a developer who belongs to the project team.
     * @param task Task object to create
     * @return 1 = Success, 0 = Task ID already exists, -1 = Developer not in project team, -2 = Project does not exist
     */
    public int createTask(Task task) {
        if (getTaskById(task.getTaskId()) != null) {
            return 0; // Already exists
        }
        if (!projectService.projectExists(task.getProjectId())) {
            return -2; // Project does not exist
        }
        if (!projectService.isDeveloperInProject(task.getProjectId(), task.getAssignedTo())) {
            return -1; // Developer is not part of this project's team
        }

        String sql = "INSERT INTO tasks (task_id, project_id, task_name, description, assigned_to, status, progress) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, task.getTaskId());
            ps.setInt(2, task.getProjectId());
            ps.setString(3, task.getTaskName());
            ps.setString(4, task.getDescription());
            ps.setInt(5, task.getAssignedTo());
            ps.setString(6, task.getStatus());
            ps.setInt(7, task.getProgress());

            ps.executeUpdate();
            return 1;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error creating task: " + e.getMessage(), e);
        }
    }
    public List<Task> getTasksByStatus(List<Task> allTasks, String status) {
        return allTasks.stream()
                .filter(t -> t.getStatus().equalsIgnoreCase(status))
                .sorted((t1, t2) -> Integer.compare(t1.getTaskId(), t2.getTaskId()))
                .toList();
    }
}
