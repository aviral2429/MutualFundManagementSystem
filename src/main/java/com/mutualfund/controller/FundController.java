package com.mutualfund.controller;

import com.mutualfund.dao.FundDAO;
import com.mutualfund.model.Fund;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * Controller for mutual fund operations: validation + delegation to FundDAO
 */
public class FundController {
    private static final String[] VALID_TYPES = {"EQUITY", "DEBT", "HYBRID", "ELSS", "INDEX", "LIQUID"};

    private final FundDAO fundDAO;

    public FundController() {
        this.fundDAO = new FundDAO();
    }

    public int addFund(Fund fund) throws SQLException {
        validateFund(fund);
        return fundDAO.addFund(fund);
    }

    public boolean updateFund(Fund fund) throws SQLException {
        validateFund(fund);
        if (fund.getFundId() <= 0) {
            throw new IllegalArgumentException("Invalid fund ID");
        }
        return fundDAO.updateFund(fund);
    }

    /**
     * Update the NAV of a fund; also records the value in fund_performance
     */
    public boolean updateNav(int fundId, double newNav) throws SQLException {
        if (fundId <= 0) {
            throw new IllegalArgumentException("Invalid fund ID");
        }
        if (newNav <= 0) {
            throw new IllegalArgumentException("NAV must be greater than zero");
        }
        return fundDAO.updateNav(fundId, newNav);
    }

    public Fund getFundById(int fundId) throws SQLException {
        return fundDAO.getFundById(fundId);
    }

    public List<Fund> getAllFunds() throws SQLException {
        return fundDAO.getAllFunds();
    }

    public List<Fund> getFundsByType(String fundType) throws SQLException {
        if (!isValidType(fundType)) {
            throw new IllegalArgumentException("Invalid fund type: " + fundType);
        }
        return fundDAO.getFundsByType(fundType);
    }

    public List<Fund> searchFunds(String searchTerm) throws SQLException {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return fundDAO.getAllFunds();
        }
        return fundDAO.searchFunds(searchTerm.trim());
    }

    public List<Fund.Option> getAmcOptions() throws SQLException {
        return fundDAO.getAmcOptions();
    }

    public List<Fund.Option> getCategoryOptions() throws SQLException {
        return fundDAO.getCategoryOptions();
    }

    public static String[] getFundTypes() {
        return VALID_TYPES.clone();
    }

    private void validateFund(Fund fund) {
        if (fund == null) {
            throw new IllegalArgumentException("Fund cannot be null");
        }
        if (fund.getFundName() == null || fund.getFundName().trim().isEmpty()) {
            throw new IllegalArgumentException("Fund name cannot be empty");
        }
        if (fund.getAmcId() <= 0) {
            throw new IllegalArgumentException("Please select an AMC");
        }
        if (fund.getCategoryId() <= 0) {
            throw new IllegalArgumentException("Please select a category");
        }
        if (!isValidType(fund.getFundType())) {
            throw new IllegalArgumentException("Invalid fund type: " + fund.getFundType());
        }
        if (fund.getNav() <= 0) {
            throw new IllegalArgumentException("NAV must be greater than zero");
        }
        if (fund.getMinInvestment() < 0) {
            throw new IllegalArgumentException("Minimum investment cannot be negative");
        }
        if (fund.getExpenseRatio() < 0 || fund.getExpenseRatio() > 5) {
            throw new IllegalArgumentException("Expense ratio must be between 0 and 5%");
        }
        if (fund.getLaunchDate() == null || fund.getLaunchDate().after(new Date())) {
            throw new IllegalArgumentException("Launch date must be today or earlier");
        }
        if (fund.getLockInPeriod() < 0) {
            throw new IllegalArgumentException("Lock-in period cannot be negative");
        }
        if ("ELSS".equals(fund.getFundType()) && fund.getLockInPeriod() < 36) {
            throw new IllegalArgumentException("ELSS funds must have a lock-in of at least 36 months");
        }
    }

    private boolean isValidType(String type) {
        if (type == null) return false;
        for (String t : VALID_TYPES) {
            if (t.equals(type)) return true;
        }
        return false;
    }
}
