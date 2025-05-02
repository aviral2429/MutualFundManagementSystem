package com.mutualfund.controller;

import com.mutualfund.dao.InvestorDAO;
import com.mutualfund.model.Investor;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * Controller class for Investor-related operations
 */
public class InvestorController {
    private InvestorDAO investorDAO;

    /**
     * Constructor
     */
    public InvestorController() {
        this.investorDAO = new InvestorDAO();
    }

    /**
     * Add a new investor
     * @param investor Investor object to add
     * @return The investor ID of the newly added investor
     * @throws SQLException if a database error occurs
     */
    public int addInvestor(Investor investor) throws SQLException {
        // Validate investor data
        validateInvestor(investor);

        // Add the investor to the database
        return investorDAO.addInvestor(investor);
    }

    /**
     * Update an existing investor
     * @param investor Investor object with updated information
     * @return true if successful, false otherwise
     * @throws SQLException if a database error occurs
     */
    public boolean updateInvestor(Investor investor) throws SQLException {
        // Validate investor data
        validateInvestor(investor);

        // Update the investor in the database
        return investorDAO.updateInvestor(investor);
    }

    /**
     * Get an investor by ID
     * @param investorId ID of the investor to retrieve
     * @return Investor object if found, null otherwise
     * @throws SQLException if a database error occurs
     */
    public Investor getInvestorById(int investorId) throws SQLException {
        return investorDAO.getInvestorById(investorId);
    }

    /**
     * Get investor by PAN number
     * @param panNumber PAN number to search for
     * @return Investor object if found, null otherwise
     * @throws SQLException if a database error occurs
     */
    public Investor getInvestorByPan(String panNumber) throws SQLException {
        if (panNumber == null || panNumber.isEmpty()) {
            throw new IllegalArgumentException("PAN number cannot be empty");
        }

        // Validate PAN format (10 characters, alphanumeric)
        if (!panNumber.matches("^[A-Z]{5}[0-9]{4}[A-Z]{1}$")) {
            throw new IllegalArgumentException("Invalid PAN format. Must be 10 characters (e.g., ABCDE1234F)");
        }

        return investorDAO.getInvestorByPan(panNumber);
    }

    /**
     * Get all investors
     * @return List of all investors
     * @throws SQLException if a database error occurs
     */
    public List<Investor> getAllInvestors() throws SQLException {
        return investorDAO.getAllInvestors();
    }

    /**
     * Search for investors by name or PAN
     * @param searchTerm Search term for name or PAN
     * @return List of matching investors
     * @throws SQLException if a database error occurs
     */
    public List<Investor> searchInvestors(String searchTerm) throws SQLException {
        if (searchTerm == null || searchTerm.isEmpty()) {
            throw new IllegalArgumentException("Search term cannot be empty");
        }

        return investorDAO.searchInvestors(searchTerm);
    }

    /**
     * Delete (deactivate) an investor
     * @param investorId ID of the investor to delete
     * @return true if successful, false otherwise
     * @throws SQLException if a database error occurs
     */
    public boolean deleteInvestor(int investorId) throws SQLException {
        return investorDAO.deleteInvestor(investorId);
    }

    /**
     * Validate investor data
     * @param investor Investor object to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateInvestor(Investor investor) {
        if (investor == null) {
            throw new IllegalArgumentException("Investor cannot be null");
        }

        if (investor.getFirstName() == null || investor.getFirstName().isEmpty()) {
            throw new IllegalArgumentException("First name cannot be empty");
        }

        if (investor.getLastName() == null || investor.getLastName().isEmpty()) {
            throw new IllegalArgumentException("Last name cannot be empty");
        }

        if (investor.getDateOfBirth() == null) {
            throw new IllegalArgumentException("Date of birth cannot be empty");
        }

        // Validate date of birth (must be in the past and investor must be at least 18 years old)
        Date now = new Date();
        if (investor.getDateOfBirth().after(now)) {
            throw new IllegalArgumentException("Date of birth cannot be in the future");
        }

        // Calculate age
        long diffInMillis = now.getTime() - investor.getDateOfBirth().getTime();
        long ageInYears = diffInMillis / (1000L * 60 * 60 * 24 * 365);
        if (ageInYears < 18) {
            throw new IllegalArgumentException("Investor must be at least 18 years old");
        }

        if (investor.getGender() == null || investor.getGender().isEmpty()) {
            throw new IllegalArgumentException("Gender cannot be empty");
        }

        if (investor.getPanNumber() == null || investor.getPanNumber().isEmpty()) {
            throw new IllegalArgumentException("PAN number cannot be empty");
        }

        // Validate PAN format (10 characters, alphanumeric)
        if (!investor.getPanNumber().matches("^[A-Z]{5}[0-9]{4}[A-Z]{1}$")) {
            throw new IllegalArgumentException("Invalid PAN format. Must be 10 characters (e.g., ABCDE1234F)");
        }

        if (investor.getEmail() != null && !investor.getEmail().isEmpty()) {
            // Validate email format
            if (!investor.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                throw new IllegalArgumentException("Invalid email format");
            }
        }

        if (investor.getPhone() == null || investor.getPhone().isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be empty");
        }

        // Validate phone format (10 digits)
        if (!investor.getPhone().matches("^[0-9]{10}$")) {
            throw new IllegalArgumentException("Invalid phone format. Must be 10 digits");
        }
    }
}