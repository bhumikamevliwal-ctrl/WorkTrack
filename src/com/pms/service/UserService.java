package com.pms.service;

import com.pms.exception.AuthenticationException;
import com.pms.exception.DatabaseOperationException;
import com.pms.model.Developer;
import com.pms.model.Manager;
import com.pms.model.ProductOwner;
import com.pms.model.User;
import com.pms.utilities.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service Class: UserService
 * Demonstrates:
 * - JDBC CRUD and ResultSet Processing (Unit 19-20)
 * - Polymorphic Object Creation from Database records (Unit 1)
 * - Try-with-resources for automatic resource closing (Unit 3, 19)
 * - Collections Framework (List & ArrayList) for in-memory mapping (Unit 5)
 */
public class UserService {

    /**
     * Authenticates user credentials against the MySQL database.
     * Returns the appropriate subclass (Manager, ProductOwner, Developer) polymorphically.
     *
     * @param username The entered username
     * @param password The entered password
     * @return User object corresponding to the matched role
     * @throws AuthenticationException if credentials do not match
     * @throws DatabaseOperationException if a database error occurs
     */
    public User login(String username, String password) throws AuthenticationException {
        String sql = "SELECT user_id, name, username, password, role FROM users WHERE username = ? AND password = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("user_id");
                    String name = rs.getString("name");
                    String uname = rs.getString("username");
                    String pwd = rs.getString("password");
                    String role = rs.getString("role");

                    // Polymorphic instantiation based on database role column
                    if ("Manager".equalsIgnoreCase(role)) {
                        return new Manager(id, name, uname, pwd);
                    } else if ("ProductOwner".equalsIgnoreCase(role)) {
                        return new ProductOwner(id, name, uname, pwd);
                    } else if ("Developer".equalsIgnoreCase(role)) {
                        return new Developer(id, name, uname, pwd);
                    } else {
                        throw new AuthenticationException("Unknown user role encountered: " + role);
                    }
                } else {
                    throw new AuthenticationException("Invalid username or password. Please try again.");
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Database error during login authentication: " + e.getMessage(), e);
        }
    }

    /**
     * Retrieves all developers from the database for team allocation.
     * @return List of Developer objects
     */
    public List<Developer> getAllDevelopers() {
        List<Developer> developers = new ArrayList<>();
        String sql = "SELECT user_id, name, username, password FROM users WHERE role = 'Developer' ORDER BY user_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("user_id");
                String name = rs.getString("name");
                String uname = rs.getString("username");
                String pwd = rs.getString("password");
                developers.add(new Developer(id, name, uname, pwd));
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error fetching developers: " + e.getMessage(), e);
        }
        return developers;
    }

    /**
     * Checks if a user exists with the given ID and has role 'Developer'.
     * @param userId The ID of the user
     * @return true if valid developer, false otherwise
     */
    public boolean isValidDeveloper(int userId) {
        String sql = "SELECT 1 FROM users WHERE user_id = ? AND role = 'Developer'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error verifying developer: " + e.getMessage(), e);
        }
    }

    /**
     * Fetches developer name by user_id
     * @param userId user ID
     * @return User name or "Unknown"
     */
    public String getUserNameById(int userId) {
        String sql = "SELECT name FROM users WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("name");
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error fetching user name: " + e.getMessage(), e);
        }
        return "Unknown";
    }
}
