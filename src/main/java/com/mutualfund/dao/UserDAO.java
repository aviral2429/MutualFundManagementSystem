package com.mutualfund.dao;

import com.mutualfund.model.User;
import com.mutualfund.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for User-related database operations
 */
public class UserDAO {

    /**
     * Add a new user to the database
     * @param user User object to add
     * @return The user ID of the newly added user
     * @throws SQLException if a database error occurs
     */
    public int addUser(User user) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        int userId = -1;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "INSERT INTO users (username, password_hash, full_name, email, role, is_active) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";

            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPasswordHash());
            stmt.setString(3, user.getFullName());
            stmt.setString(4, user.getEmail());
            stmt.setString(5, user.getRole());
            stmt.setBoolean(6, user.isActive());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating user failed, no rows affected.");
            }

            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                userId = rs.getInt(1);
                user.setUserId(userId);
            } else {
                throw new SQLException("Creating user failed, no ID obtained.");
            }

            return userId;
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    /**
     * Update an existing user in the database
     * @param user User object with updated information
     * @return true if successful, false otherwise
     * @throws SQLException if a database error occurs
     */
    public boolean updateUser(User user) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "UPDATE users SET full_name = ?, email = ?, role = ?, is_active = ?, updated_at = NOW() " +
                    "WHERE user_id = ?";

            stmt = conn.prepareStatement(sql);

            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getRole());
            stmt.setBoolean(4, user.isActive());
            stmt.setInt(5, user.getUserId());

            int affectedRows = stmt.executeUpdate();

            return affectedRows > 0;
        } finally {
            DatabaseUtil.closeResources(null, stmt, conn);
        }
    }

    /**
     * Update a user's password
     * @param userId ID of the user to update
     * @param newPasswordHash New password hash
     * @return true if successful, false otherwise
     * @throws SQLException if a database error occurs
     */
    public boolean updatePassword(int userId, String newPasswordHash) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "UPDATE users SET password_hash = ?, updated_at = NOW() WHERE user_id = ?";

            stmt = conn.prepareStatement(sql);

            stmt.setString(1, newPasswordHash);
            stmt.setInt(2, userId);

            int affectedRows = stmt.executeUpdate();

            return affectedRows > 0;
        } finally {
            DatabaseUtil.closeResources(null, stmt, conn);
        }
    }

    /**
     * Update a user's last login timestamp
     * @param userId ID of the user to update
     * @return true if successful, false otherwise
     * @throws SQLException if a database error occurs
     */
    public boolean updateLastLogin(int userId) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "UPDATE users SET last_login = NOW() WHERE user_id = ?";

            stmt = conn.prepareStatement(sql);

            stmt.setInt(1, userId);

            int affectedRows = stmt.executeUpdate();

            return affectedRows > 0;
        } finally {
            DatabaseUtil.closeResources(null, stmt, conn);
        }
    }

    /**
     * Get a user by ID
     * @param userId ID of the user to retrieve
     * @return User object if found, null otherwise
     * @throws SQLException if a database error occurs
     */
    public User getUserById(int userId) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        User user = null;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "SELECT * FROM users WHERE user_id = ?";

            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);

            rs = stmt.executeQuery();

            if (rs.next()) {
                user = mapResultSetToUser(rs);
            }

            return user;
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    /**
     * Get a user by username
     * @param username Username to search for
     * @return User object if found, null otherwise
     * @throws SQLException if a database error occurs
     */
    public User getUserByUsername(String username) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        User user = null;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "SELECT * FROM users WHERE username = ?";

            stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);

            rs = stmt.executeQuery();

            if (rs.next()) {
                user = mapResultSetToUser(rs);
            }

            return user;
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    /**
     * Get all users
     * @return List of all users
     * @throws SQLException if a database error occurs
     */
    public List<User> getAllUsers() throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<User> users = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "SELECT * FROM users ORDER BY username";

            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                User user = mapResultSetToUser(rs);
                users.add(user);
            }

            return users;
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    /**
     * Authenticate a user
     * @param username Username
     * @param passwordHash Password hash to verify
     * @return User object if authentication successful, null otherwise
     * @throws SQLException if a database error occurs
     */
    public User authenticate(String username, String passwordHash) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        User user = null;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "SELECT * FROM users WHERE username = ? AND password_hash = ? AND is_active = 1";

            stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, passwordHash);

            rs = stmt.executeQuery();

            if (rs.next()) {
                user = mapResultSetToUser(rs);
                // Update last login timestamp
                updateLastLogin(user.getUserId());
            }

            return user;
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    /**
     * Delete (deactivate) a user
     * @param userId ID of the user to delete
     * @return true if successful, false otherwise
     * @throws SQLException if a database error occurs
     */
    public boolean deleteUser(int userId) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "UPDATE users SET is_active = 0, updated_at = NOW() WHERE user_id = ?";

            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);

            int affectedRows = stmt.executeUpdate();

            return affectedRows > 0;
        } finally {
            DatabaseUtil.closeResources(null, stmt, conn);
        }
    }

    /**
     * Helper method to map a ResultSet row to a User object
     * @param rs ResultSet containing user data
     * @return Populated User object
     * @throws SQLException if a database error occurs
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();

        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setRole(rs.getString("role"));

        Timestamp lastLogin = rs.getTimestamp("last_login");
        if (lastLogin != null) {
            user.setLastLogin(new java.util.Date(lastLogin.getTime()));
        }

        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setUpdatedAt(rs.getTimestamp("updated_at"));
        user.setActive(rs.getBoolean("is_active"));

        return user;
    }
}