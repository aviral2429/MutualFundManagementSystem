package com.mutualfund.controller;

import com.mutualfund.dao.UserDAO;
import com.mutualfund.model.User;

import java.sql.SQLException;
import java.util.List;

/**
 * Controller class for User-related operations
 */
public class UserController {
    private UserDAO userDAO;

    /**
     * Constructor
     */
    public UserController() {
        this.userDAO = new UserDAO();
    }

    /**
     * Add a new user
     * @param user User object to add
     * @return The user ID of the newly added user
     * @throws SQLException if a database error occurs
     */
    public int addUser(User user) throws SQLException {
        // Validate user data
        validateUser(user);

        // Add the user to the database
        return userDAO.addUser(user);
    }

    /**
     * Update an existing user
     * @param user User object with updated information
     * @return true if successful, false otherwise
     * @throws SQLException if a database error occurs
     */
    public boolean updateUser(User user) throws SQLException {
        // Validate user data
        validateUser(user);

        // Update the user in the database
        return userDAO.updateUser(user);
    }

    /**
     * Update a user's password
     * @param userId ID of the user to update
     * @param newPasswordHash New password hash
     * @return true if successful, false otherwise
     * @throws SQLException if a database error occurs
     */
    public boolean updatePassword(int userId, String newPasswordHash) throws SQLException {
        // Validate password hash
        if (newPasswordHash == null || newPasswordHash.isEmpty()) {
            throw new IllegalArgumentException("Password hash cannot be empty");
        }

        // Update the password in the database
        return userDAO.updatePassword(userId, newPasswordHash);
    }

    /**
     * Get a user by ID
     * @param userId ID of the user to retrieve
     * @return User object if found, null otherwise
     * @throws SQLException if a database error occurs
     */
    public User getUserById(int userId) throws SQLException {
        return userDAO.getUserById(userId);
    }

    /**
     * Get a user by username
     * @param username Username to search for
     * @return User object if found, null otherwise
     * @throws SQLException if a database error occurs
     */
    public User getUserByUsername(String username) throws SQLException {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }

        return userDAO.getUserByUsername(username);
    }

    /**
     * Get all users
     * @return List of all users
     * @throws SQLException if a database error occurs
     */
    public List<User> getAllUsers() throws SQLException {
        return userDAO.getAllUsers();
    }

    /**
     * Authenticate a user
     * @param username Username
     * @param passwordHash Password hash to verify
     * @return User object if authentication successful, null otherwise
     * @throws SQLException if a database error occurs
     */
    public User authenticate(String username, String passwordHash) throws SQLException {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }

        if (passwordHash == null || passwordHash.isEmpty()) {
            throw new IllegalArgumentException("Password hash cannot be empty");
        }

        return userDAO.authenticate(username, passwordHash);
    }

    /**
     * Delete (deactivate) a user
     * @param userId ID of the user to delete
     * @return true if successful, false otherwise
     * @throws SQLException if a database error occurs
     */
    public boolean deleteUser(int userId) throws SQLException {
        return userDAO.deleteUser(userId);
    }

    /**
     * Validate user data
     * @param user User object to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }

        if (user.getPasswordHash() == null || user.getPasswordHash().isEmpty()) {
            throw new IllegalArgumentException("Password hash cannot be empty");
        }

        if (user.getFullName() == null || user.getFullName().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty");
        }

        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }

        if (user.getRole() == null || user.getRole().isEmpty()) {
            throw new IllegalArgumentException("Role cannot be empty");
        }

        // Validate email format
        if (!user.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }

        // Validate role
        if (!user.getRole().equals("ADMIN") && !user.getRole().equals("MANAGER") &&
                !user.getRole().equals("AGENT") && !user.getRole().equals("VIEWER")) {
            throw new IllegalArgumentException("Invalid role. Must be ADMIN, MANAGER, AGENT, or VIEWER");
        }
    }
}