package com.pms.service;

import com.pms.exception.DatabaseOperationException;
import com.pms.model.Requirement;
import com.pms.utilities.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service Class: RequirementService
 * Demonstrates:
 * - Full CRUD Operations with PreparedStatement (Unit 19, 20)
 * - ResultSet Processing & Collection Mapping (Unit 20, 5)
 */
public class RequirementService {

    private final ProjectService projectService = new ProjectService();

    /**
     * Adds a new requirement for a project.
     * @param req Requirement object
     * @return 1 = Success, 0 = Duplicate Requirement ID, -1 = Project not found
     */
    public int addRequirement(Requirement req) {
        if (!projectService.projectExists(req.getProjectId())) {
            return -1; // Project does not exist
        }
        if (getRequirementById(req.getRequirementId()) != null) {
            return 0; // Duplicate ID
        }

        String sql = "INSERT INTO requirements (requirement_id, project_id, title, description, priority, acceptance_criteria) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, req.getRequirementId());
            ps.setInt(2, req.getProjectId());
            ps.setString(3, req.getTitle());
            ps.setString(4, req.getDescription());
            ps.setString(5, req.getPriority());
            ps.setString(6, req.getAcceptanceCriteria());

            ps.executeUpdate();
            return 1;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error adding requirement: " + e.getMessage(), e);
        }
    }

    /**
     * Retrieves all requirements associated with a project.
     * @param projectId Project ID
     * @return List of Requirement objects
     */
    public List<Requirement> getRequirementsByProject(int projectId) {
        List<Requirement> list = new ArrayList<>();
        String sql = "SELECT requirement_id, project_id, title, description, priority, acceptance_criteria " +
                     "FROM requirements WHERE project_id = ? ORDER BY requirement_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Requirement(
                            rs.getInt("requirement_id"),
                            rs.getInt("project_id"),
                            rs.getString("title"),
                            rs.getString("description"),
                            rs.getString("priority"),
                            rs.getString("acceptance_criteria")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error fetching requirements for project " + projectId + ": " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Fetches a requirement by ID.
     * @param reqId Requirement ID
     * @return Requirement object or null
     */
    public Requirement getRequirementById(int reqId) {
        String sql = "SELECT requirement_id, project_id, title, description, priority, acceptance_criteria " +
                     "FROM requirements WHERE requirement_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, reqId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Requirement(
                            rs.getInt("requirement_id"),
                            rs.getInt("project_id"),
                            rs.getString("title"),
                            rs.getString("description"),
                            rs.getString("priority"),
                            rs.getString("acceptance_criteria")
                    );
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error fetching requirement by ID: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Updates requirement title and description.
     * @param reqId Requirement ID
     * @param title New title
     * @param description New description
     * @return true if updated successfully
     */
    public boolean updateRequirement(int reqId, String title, String description) {
        String sql = "UPDATE requirements SET title = ?, description = ? WHERE requirement_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, title);
            ps.setString(2, description);
            ps.setInt(3, reqId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error updating requirement: " + e.getMessage(), e);
        }
    }

    /**
     * Updates requirement priority.
     * @param reqId Requirement ID
     * @param priority New priority (High, Medium, Low)
     * @return true if updated successfully
     */
    public boolean updatePriority(int reqId, String priority) {
        String sql = "UPDATE requirements SET priority = ? WHERE requirement_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, priority);
            ps.setInt(2, reqId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error updating requirement priority: " + e.getMessage(), e);
        }
    }

    /**
     * Updates acceptance criteria for a requirement.
     * @param reqId Requirement ID
     * @param criteria New criteria
     * @return true if updated successfully
     */
    public boolean updateAcceptanceCriteria(int reqId, String criteria) {
        String sql = "UPDATE requirements SET acceptance_criteria = ? WHERE requirement_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, criteria);
            ps.setInt(2, reqId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error updating acceptance criteria: " + e.getMessage(), e);
        }
    }

    /**
     * Deletes a requirement by ID.
     * @param reqId Requirement ID
     * @return true if deleted
     */
    public boolean deleteRequirement(int reqId) {
        String sql = "DELETE FROM requirements WHERE requirement_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, reqId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error deleting requirement: " + e.getMessage(), e);
        }
    }
}
