package com.mutualfund.controller;

import com.mutualfund.dao.InvestmentDAO;
import com.mutualfund.model.Investment;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * Controller class for Investment-related operations
 */
public class InvestmentController {
    private InvestmentDAO investmentDAO;

    /**
     * Constructor
     */
    public InvestmentController() {
        this.investmentDAO = new InvestmentDAO();
    }

    /**
     * Add a new investment transaction
     * @param investment Investment object to add
     * @return The transaction ID of the newly added investment
     * @throws SQLException if a database error occurs
     */
    public int addInvestment(Investment investment) throws SQLException {
        // Validate investment data
        validateInvestment(investment);

        // A redemption or switch-out cannot exceed the units currently held
        if ("REDEMPTION".equals(investment.getTransactionType()) || "SWITCH_OUT".equals(investment.getTransactionType())) {
            double held = investmentDAO.getUnitsHeld(investment.getInvestorId(), investment.getFundId());
            if (investment.getUnits() > held + 1e-6) {
                throw new IllegalArgumentException(String.format(
                        "Cannot redeem %.4f units: investor holds only %.4f units of this fund",
                        investment.getUnits(), held));
            }
        }

        // Add the investment to the database
        return investmentDAO.addInvestment(investment);
    }

    /**
     * Update an existing investment transaction's status
     * @param transactionId ID of the transaction to update
     * @param newStatus New status value
     * @return true if successful, false otherwise
     * @throws SQLException if a database error occurs
     */
    public boolean updateTransactionStatus(int transactionId, String newStatus) throws SQLException {
        // Validate status
        if (newStatus == null || newStatus.isEmpty()) {
            throw new IllegalArgumentException("Status cannot be empty");
        }

        // Validate status value
        if (!isValidStatus(newStatus)) {
            throw new IllegalArgumentException("Invalid status: " + newStatus);
        }

        // Update the status in the database
        return investmentDAO.updateTransactionStatus(transactionId, newStatus);
    }

    /**
     * Get an investment by ID
     * @param transactionId ID of the investment to retrieve
     * @return Investment object if found, null otherwise
     * @throws SQLException if a database error occurs
     */
    public Investment getInvestmentById(int transactionId) throws SQLException {
        return investmentDAO.getInvestmentById(transactionId);
    }

    /**
     * Get all investments for an investor
     * @param investorId ID of the investor
     * @return List of investments for the investor
     * @throws SQLException if a database error occurs
     */
    public List<Investment> getInvestmentsByInvestor(int investorId) throws SQLException {
        return investmentDAO.getInvestmentsByInvestor(investorId);
    }

    /**
     * Get all investments for a fund
     * @param fundId ID of the fund
     * @return List of investments for the fund
     * @throws SQLException if a database error occurs
     */
    public List<Investment> getInvestmentsByFund(int fundId) throws SQLException {
        return investmentDAO.getInvestmentsByFund(fundId);
    }

    /**
     * Get all investments for a date range
     * @param startDate Start date for the range
     * @param endDate End date for the range
     * @return List of investments in the date range
     * @throws SQLException if a database error occurs
     */
    public List<Investment> getInvestmentsByDateRange(Date startDate, Date endDate) throws SQLException {
        if (startDate == null) {
            throw new IllegalArgumentException("Start date cannot be null");
        }

        if (endDate == null) {
            throw new IllegalArgumentException("End date cannot be null");
        }

        if (startDate.after(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }

        return investmentDAO.getInvestmentsByDateRange(startDate, endDate);
    }

    /**
     * Get recent investments
     * @param limit Maximum number of investments to retrieve
     * @return List of recent investments
     * @throws SQLException if a database error occurs
     */
    public List<Investment> getAllInvestments() throws SQLException {
        return investmentDAO.getAllInvestments();
    }

    public double getUnitsHeld(int investorId, int fundId) throws SQLException {
        return investmentDAO.getUnitsHeld(investorId, fundId);
    }

    public List<Investment> getRecentInvestments(int limit) throws SQLException {
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be greater than zero");
        }

        return investmentDAO.getRecentInvestments(limit);
    }

    /**
     * Validate investment data
     * @param investment Investment object to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateInvestment(Investment investment) {
        if (investment == null) {
            throw new IllegalArgumentException("Investment cannot be null");
        }

        if (investment.getInvestorId() <= 0) {
            throw new IllegalArgumentException("Invalid investor ID");
        }

        if (investment.getFundId() <= 0) {
            throw new IllegalArgumentException("Invalid fund ID");
        }

        if (investment.getTransactionType() == null || investment.getTransactionType().isEmpty()) {
            throw new IllegalArgumentException("Transaction type cannot be empty");
        }

        // Validate transaction type
        if (!isValidTransactionType(investment.getTransactionType())) {
            throw new IllegalArgumentException("Invalid transaction type: " + investment.getTransactionType());
        }

        if (investment.getAmount() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        if (investment.getUnits() <= 0) {
            throw new IllegalArgumentException("Units must be greater than zero");
        }

        if (investment.getNav() <= 0) {
            throw new IllegalArgumentException("NAV must be greater than zero");
        }

        if (investment.getTransactionDate() == null) {
            throw new IllegalArgumentException("Transaction date cannot be null");
        }

        // Validate transaction date (cannot be in the future)
        Date now = new Date();
        if (investment.getTransactionDate().after(now)) {
            throw new IllegalArgumentException("Transaction date cannot be in the future");
        }

        if (investment.getStatus() == null || investment.getStatus().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be empty");
        }

        // Validate status
        if (!isValidStatus(investment.getStatus())) {
            throw new IllegalArgumentException("Invalid status: " + investment.getStatus());
        }

        if (investment.getPaymentMode() == null || investment.getPaymentMode().isEmpty()) {
            throw new IllegalArgumentException("Payment mode cannot be empty");
        }

        // Validate payment mode
        if (!isValidPaymentMode(investment.getPaymentMode())) {
            throw new IllegalArgumentException("Invalid payment mode: " + investment.getPaymentMode());
        }
    }

    /**
     * Check if a transaction type is valid
     * @param transactionType Transaction type to check
     * @return true if valid, false otherwise
     */
    private boolean isValidTransactionType(String transactionType) {
        String[] validTypes = {"PURCHASE", "REDEMPTION", "SWITCH_IN", "SWITCH_OUT", "DIVIDEND"};

        for (String type : validTypes) {
            if (type.equals(transactionType)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Check if a status is valid
     * @param status Status to check
     * @return true if valid, false otherwise
     */
    private boolean isValidStatus(String status) {
        String[] validStatuses = {"PENDING", "COMPLETED", "FAILED", "CANCELLED"};

        for (String validStatus : validStatuses) {
            if (validStatus.equals(status)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Check if a payment mode is valid
     * @param paymentMode Payment mode to check
     * @return true if valid, false otherwise
     */
    private boolean isValidPaymentMode(String paymentMode) {
        String[] validModes = {"NETBANKING", "UPI", "DEBIT_CARD", "CHEQUE", "NEFT", "RTGS", "AUTO_DEBIT"};

        for (String mode : validModes) {
            if (mode.equals(paymentMode)) {
                return true;
            }
        }

        return false;
    }
}