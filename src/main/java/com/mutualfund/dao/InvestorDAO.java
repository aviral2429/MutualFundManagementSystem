package com.mutualfund.dao;

import com.mutualfund.model.Investor;
import com.mutualfund.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Data Access Object for Investor-related database operations
 */
public class InvestorDAO {

    /**
     * Add a new investor to the database
     * @param investor Investor object to add
     * @return The investor ID of the newly added investor
     * @throws SQLException if a database error occurs
     */
    public int addInvestor(Investor investor) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        int investorId = -1;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "INSERT INTO investors (first_name, last_name, date_of_birth, gender, " +
                    "pan_number, aadhar_number, email, phone, address_line1, address_line2, " +
                    "city, state, postal_code, country, occupation, annual_income, risk_profile, " +
                    "kyc_status, is_active) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String dobStr = sdf.format(investor.getDateOfBirth());

            int i = 1;
            stmt.setString(i++, investor.getFirstName());
            stmt.setString(i++, investor.getLastName());
            stmt.setString(i++, dobStr);
            stmt.setString(i++, investor.getGender());
            stmt.setString(i++, investor.getPanNumber());
            stmt.setString(i++, investor.getAadharNumber());
            stmt.setString(i++, investor.getEmail());
            stmt.setString(i++, investor.getPhone());
            stmt.setString(i++, investor.getAddressLine1());
            stmt.setString(i++, investor.getAddressLine2());
            stmt.setString(i++, investor.getCity());
            stmt.setString(i++, investor.getState());
            stmt.setString(i++, investor.getPostalCode());
            stmt.setString(i++, investor.getCountry());
            stmt.setString(i++, investor.getOccupation());
            stmt.setDouble(i++, investor.getAnnualIncome());
            stmt.setString(i++, investor.getRiskProfile());
            stmt.setString(i++, investor.getKycStatus());
            stmt.setBoolean(i++, investor.isActive());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating investor failed, no rows affected.");
            }

            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                investorId = rs.getInt(1);
                investor.setInvestorId(investorId);
            } else {
                throw new SQLException("Creating investor failed, no ID obtained.");
            }

            return investorId;
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    /**
     * Update an existing investor in the database
     * @param investor Investor object with updated information
     * @return true if successful, false otherwise
     * @throws SQLException if a database error occurs
     */
    public boolean updateInvestor(Investor investor) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "UPDATE investors SET first_name=?, last_name=?, date_of_birth=?, gender=?, " +
                    "aadhar_number=?, email=?, phone=?, address_line1=?, address_line2=?, " +
                    "city=?, state=?, postal_code=?, country=?, occupation=?, annual_income=?, " +
                    "risk_profile=?, kyc_status=?, is_active=?, updated_at=NOW() " +
                    "WHERE investor_id=?";

            stmt = conn.prepareStatement(sql);

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String dobStr = sdf.format(investor.getDateOfBirth());

            int i = 1;
            stmt.setString(i++, investor.getFirstName());
            stmt.setString(i++, investor.getLastName());
            stmt.setString(i++, dobStr);
            stmt.setString(i++, investor.getGender());
            stmt.setString(i++, investor.getAadharNumber());
            stmt.setString(i++, investor.getEmail());
            stmt.setString(i++, investor.getPhone());
            stmt.setString(i++, investor.getAddressLine1());
            stmt.setString(i++, investor.getAddressLine2());
            stmt.setString(i++, investor.getCity());
            stmt.setString(i++, investor.getState());
            stmt.setString(i++, investor.getPostalCode());
            stmt.setString(i++, investor.getCountry());
            stmt.setString(i++, investor.getOccupation());
            stmt.setDouble(i++, investor.getAnnualIncome());
            stmt.setString(i++, investor.getRiskProfile());
            stmt.setString(i++, investor.getKycStatus());
            stmt.setBoolean(i++, investor.isActive());
            stmt.setInt(i++, investor.getInvestorId());

            int affectedRows = stmt.executeUpdate();

            return affectedRows > 0;
        } finally {
            DatabaseUtil.closeResources(null, stmt, conn);
        }
    }

    /**
     * Get an investor by ID
     * @param investorId ID of the investor to retrieve
     * @return Investor object if found, null otherwise
     * @throws SQLException if a database error occurs
     */
    public Investor getInvestorById(int investorId) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        Investor investor = null;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "SELECT * FROM investors WHERE investor_id = ?";

            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, investorId);

            rs = stmt.executeQuery();

            if (rs.next()) {
                investor = mapResultSetToInvestor(rs);
            }

            return investor;
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    /**
     * Get investor by PAN number
     * @param panNumber PAN number to search for
     * @return Investor object if found, null otherwise
     * @throws SQLException if a database error occurs
     */
    public Investor getInvestorByPan(String panNumber) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        Investor investor = null;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "SELECT * FROM investors WHERE pan_number = ?";

            stmt = conn.prepareStatement(sql);
            stmt.setString(1, panNumber);

            rs = stmt.executeQuery();

            if (rs.next()) {
                investor = mapResultSetToInvestor(rs);
            }

            return investor;
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    /**
     * Get all investors
     * @return List of all investors
     * @throws SQLException if a database error occurs
     */
    public List<Investor> getAllInvestors() throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Investor> investors = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "SELECT * FROM investors ORDER BY last_name, first_name";

            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                Investor investor = mapResultSetToInvestor(rs);
                investors.add(investor);
            }

            return investors;
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    /**
     * Search for investors by name or PAN
     * @param searchTerm Search term for name or PAN
     * @return List of matching investors
     * @throws SQLException if a database error occurs
     */
    public List<Investor> searchInvestors(String searchTerm) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Investor> investors = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "SELECT * FROM investors WHERE " +
                    "CONCAT(first_name, ' ', last_name) LIKE ? OR " +
                    "pan_number LIKE ? OR " +
                    "email LIKE ? OR " +
                    "phone LIKE ? " +
                    "ORDER BY last_name, first_name";

            stmt = conn.prepareStatement(sql);

            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            stmt.setString(4, searchPattern);

            rs = stmt.executeQuery();

            while (rs.next()) {
                Investor investor = mapResultSetToInvestor(rs);
                investors.add(investor);
            }

            return investors;
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    /**
     * Delete an investor by ID
     * @param investorId ID of the investor to delete
     * @return true if successful, false otherwise
     * @throws SQLException if a database error occurs
     */
    public boolean deleteInvestor(int investorId) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "UPDATE investors SET is_active = 0 WHERE investor_id = ?";

            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, investorId);

            int affectedRows = stmt.executeUpdate();

            return affectedRows > 0;
        } finally {
            DatabaseUtil.closeResources(null, stmt, conn);
        }
    }

    /**
     * Helper method to map a ResultSet row to an Investor object
     * @param rs ResultSet containing investor data
     * @return Populated Investor object
     * @throws SQLException if a database error occurs
     */
    private Investor mapResultSetToInvestor(ResultSet rs) throws SQLException {
        Investor investor = new Investor();

        investor.setInvestorId(rs.getInt("investor_id"));
        investor.setFirstName(rs.getString("first_name"));
        investor.setLastName(rs.getString("last_name"));
        investor.setDateOfBirth(rs.getDate("date_of_birth"));
        investor.setGender(rs.getString("gender"));
        investor.setPanNumber(rs.getString("pan_number"));
        investor.setAadharNumber(rs.getString("aadhar_number"));
        investor.setEmail(rs.getString("email"));
        investor.setPhone(rs.getString("phone"));
        investor.setAddressLine1(rs.getString("address_line1"));
        investor.setAddressLine2(rs.getString("address_line2"));
        investor.setCity(rs.getString("city"));
        investor.setState(rs.getString("state"));
        investor.setPostalCode(rs.getString("postal_code"));
        investor.setCountry(rs.getString("country"));
        investor.setOccupation(rs.getString("occupation"));
        investor.setAnnualIncome(rs.getDouble("annual_income"));
        investor.setRiskProfile(rs.getString("risk_profile"));
        investor.setKycStatus(rs.getString("kyc_status"));
        investor.setRegisteredDate(rs.getTimestamp("registered_date"));
        investor.setUpdatedAt(rs.getTimestamp("updated_at"));
        investor.setActive(rs.getBoolean("is_active"));

        return investor;
    }
}