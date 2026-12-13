package com.pms.service;

import com.pms.exception.DatabaseOperationException;
import com.pms.model.Developer;
import com.pms.model.Project;
import com.pms.utilities.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service Class: ProjectService
 * Demonstrates:
 * - CRUD operations via JDBC (Unit 20)
 * - PreparedStatements with parameter binding (Unit 19)
 * - Safe Transaction Management with rollback (Unit 17, 20)
 * - Collections Framework (List & ArrayList) for storing mapped entities (Unit 5)
 */
public class ProjectService {

    private final UserService userService = new UserService();

    /**
     * Creates a new project in the database.
     * @param project The Project object containing details
     * @return true if created successfully, false if project_id already exists
     */
    public boolean createProject(Project project) {
        if (projectExists(project.getProjectId())) {
            return false;
        }

        String sql = "INSERT INTO projects (project_id, project_name, description, manager_id) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, project.getProjectId());
            ps.setString(2, project.getProjectName());
            ps.setString(3, project.getDescription());
            ps.setInt(4, project.getManagerId());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error creating project: " + e.getMessage(), e);
        }
    }

    /**
     * Checks if a project exists by project_id.
     * @param projectId Project ID
     * @return true if exists
     */
    public boolean projectExists(int projectId) {
        String sql = "SELECT 1 FROM projects WHERE project_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error checking project existence: " + e.getMessage(), e);
        }
    }

    /**
     * Retrieves all projects from the database.
     * @return List of all Project objects
     */
    public List<Project> getAllProjects() {
        List<Project> list = new ArrayList<>();
        String sql = "SELECT project_id, project_name, description, manager_id FROM projects ORDER BY project_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Project(
                        rs.getInt("project_id"),
                        rs.getString("project_name"),
                        rs.getString("description"),
                        rs.getInt("manager_id")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error retrieving projects: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Retrieves a single project by ID.
     * @param projectId Project ID
     * @return Project object or null if not found
     */
    public Project getProjectById(int projectId) {
        String sql = "SELECT project_id, project_name, description, manager_id FROM projects WHERE project_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Project(
                            rs.getInt("project_id"),
                            rs.getString("project_name"),
                            rs.getString("description"),
                            rs.getInt("manager_id")
                    );
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error fetching project by ID: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Adds a developer to a project team.
     * @param projectId ID of the project
     * @param developerId ID of the developer user
     * @return 1 = Success, 0 = Developer not found / invalid, -1 = Already added, -2 = Project not found
     */
    public int addDeveloperToTeam(int projectId, int developerId) {
        if (!projectExists(projectId)) {
            return -2; // Project not found
        }
        if (!userService.isValidDeveloper(developerId)) {
            return 0; // Not a valid developer
        }
        if (isDeveloperInProject(projectId, developerId)) {
            return -1; // Already in project team
        }

        String sql = "INSERT INTO project_team (project_id, user_id) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, projectId);
            ps.setInt(2, developerId);
            ps.executeUpdate();
            return 1;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error adding developer to project team: " + e.getMessage(), e);
        }
    }

    /**
     * Checks if a developer is already a member of a project team.
     * @param projectId Project ID
     * @param developerId Developer User ID
     * @return true if already in team
     */
    public boolean isDeveloperInProject(int projectId, int developerId) {
        String sql = "SELECT 1 FROM project_team WHERE project_id = ? AND user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, projectId);
            ps.setInt(2, developerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error checking team membership: " + e.getMessage(), e);
        }
    }

    /**
     * Retrieves all developers assigned to a project team.
     * @param projectId Project ID
     * @return List of Developer objects
     */
    public List<Developer> getTeamMembers(int projectId) {
        List<Developer> team = new ArrayList<>();
        String sql = "SELECT u.user_id, u.name, u.username, u.password " +
                     "FROM users u " +
                     "INNER JOIN project_team pt ON u.user_id = pt.user_id " +
                     "WHERE pt.project_id = ? ORDER BY u.user_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    team.add(new Developer(
                            rs.getInt("user_id"),
                            rs.getString("name"),
                            rs.getString("username"),
                            rs.getString("password")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error fetching project team: " + e.getMessage(), e);
        }
        return team;
    }

    /**
     * Deletes a project and its associated tasks, requirements, and team assignments.
     * Demonstrates: JDBC Transactions (setAutoCommit(false), commit(), rollback())
     *
     * @param projectId ID of the project to delete
     * @return true if deleted successfully, false if project does not exist
     */
    public boolean deleteProject(int projectId) {
        if (!projectExists(projectId)) {
            return false;
        }

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            // Begin Transaction
            con.setAutoCommit(false);

            // Step 1: Delete Tasks related to project
            try (PreparedStatement psTasks = con.prepareStatement("DELETE FROM tasks WHERE project_id = ?")) {
                psTasks.setInt(1, projectId);
                psTasks.executeUpdate();
            }

            // Step 2: Delete Requirements related to project
            try (PreparedStatement psReq = con.prepareStatement("DELETE FROM requirements WHERE project_id = ?")) {
                psReq.setInt(1, projectId);
                psReq.executeUpdate();
            }

            // Step 3: Delete Project Team records
            try (PreparedStatement psTeam = con.prepareStatement("DELETE FROM project_team WHERE project_id = ?")) {
                psTeam.setInt(1, projectId);
                psTeam.executeUpdate();
            }

            // Step 4: Delete Project record
            try (PreparedStatement psProj = con.prepareStatement("DELETE FROM projects WHERE project_id = ?")) {
                psProj.setInt(1, projectId);
                psProj.executeUpdate();
            }

            // Commit Transaction if all steps succeeded
            con.commit();
            return true;

        } catch (SQLException e) {
            if (con != null) {
                try {
                    // Rollback in case of any failure
                    con.rollback();
                } catch (SQLException ex) {
                    System.err.println("Rollback failed: " + ex.getMessage());
                }
            }
            throw new DatabaseOperationException("Error deleting project in transaction: " + e.getMessage(), e);
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
}
