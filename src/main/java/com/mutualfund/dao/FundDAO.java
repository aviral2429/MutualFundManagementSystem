package com.mutualfund.dao;

import com.mutualfund.model.Fund;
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
 * Data Access Object for Fund-related database operations
 */
public class FundDAO {

    /**
     * Add a new fund to the database
     * @param fund Fund object to add
     * @return The fund ID of the newly added fund
     * @throws SQLException if a database error occurs
     */
    public int addFund(Fund fund) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        int fundId = -1;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "INSERT INTO mutual_funds (amc_id, category_id, fund_name, fund_type, " +
                    "nav, min_investment, expense_ratio, launch_date, fund_manager, " +
                    "benchmark, investment_objective, exit_load, lock_in_period, fund_size, is_active) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String launchDateStr = sdf.format(fund.getLaunchDate());

            int i = 1;
            stmt.setInt(i++, fund.getAmcId());
            stmt.setInt(i++, fund.getCategoryId());
            stmt.setString(i++, fund.getFundName());
            stmt.setString(i++, fund.getFundType());
            stmt.setDouble(i++, fund.getNav());
            stmt.setDouble(i++, fund.getMinInvestment());
            stmt.setDouble(i++, fund.getExpenseRatio());
            stmt.setString(i++, launchDateStr);
            stmt.setString(i++, fund.getFundManager());
            stmt.setString(i++, fund.getBenchmark());
            stmt.setString(i++, fund.getInvestmentObjective());
            stmt.setString(i++, fund.getExitLoad());
            stmt.setInt(i++, fund.getLockInPeriod());
            stmt.setDouble(i++, fund.getFundSize());
            stmt.setBoolean(i++, fund.isActive());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating fund failed, no rows affected.");
            }

            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                fundId = rs.getInt(1);
                fund.setFundId(fundId);
            } else {
                throw new SQLException("Creating fund failed, no ID obtained.");
            }

            return fundId;
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    /**
     * Update an existing fund in the database
     * @param fund Fund object with updated information
     * @return true if successful, false otherwise
     * @throws SQLException if a database error occurs
     */
    public boolean updateFund(Fund fund) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "UPDATE mutual_funds SET amc_id=?, category_id=?, fund_name=?, fund_type=?, " +
                    "nav=?, min_investment=?, expense_ratio=?, fund_manager=?, " +
                    "benchmark=?, investment_objective=?, exit_load=?, lock_in_period=?, " +
                    "fund_size=?, is_active=?, updated_at=NOW() " +
                    "WHERE fund_id=?";

            stmt = conn.prepareStatement(sql);

            int i = 1;
            stmt.setInt(i++, fund.getAmcId());
            stmt.setInt(i++, fund.getCategoryId());
            stmt.setString(i++, fund.getFundName());
            stmt.setString(i++, fund.getFundType());
            stmt.setDouble(i++, fund.getNav());
            stmt.setDouble(i++, fund.getMinInvestment());
            stmt.setDouble(i++, fund.getExpenseRatio());
            stmt.setString(i++, fund.getFundManager());
            stmt.setString(i++, fund.getBenchmark());
            stmt.setString(i++, fund.getInvestmentObjective());
            stmt.setString(i++, fund.getExitLoad());
            stmt.setInt(i++, fund.getLockInPeriod());
            stmt.setDouble(i++, fund.getFundSize());
            stmt.setBoolean(i++, fund.isActive());
            stmt.setInt(i++, fund.getFundId());

            int affectedRows = stmt.executeUpdate();

            return affectedRows > 0;
        } finally {
            DatabaseUtil.closeResources(null, stmt, conn);
        }
    }

    /**
     * Update just the NAV of a fund
     * @param fundId ID of the fund to update
     * @param newNav New NAV value
     * @return true if successful, false otherwise
     * @throws SQLException if a database error occurs
     */
    public boolean updateNav(int fundId, double newNav) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "UPDATE mutual_funds SET nav = ?, updated_at = NOW() WHERE fund_id = ?";

            stmt = conn.prepareStatement(sql);
            stmt.setDouble(1, newNav);
            stmt.setInt(2, fundId);

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                // Add a record to fund_performance
                String perfSql = "INSERT INTO fund_performance (fund_id, date, nav) VALUES (?, CURDATE(), ?)";
                PreparedStatement perfStmt = conn.prepareStatement(perfSql);
                perfStmt.setInt(1, fundId);
                perfStmt.setDouble(2, newNav);
                perfStmt.executeUpdate();
                perfStmt.close();

                return true;
            }

            return false;
        } finally {
            DatabaseUtil.closeResources(null, stmt, conn);
        }
    }

    /**
     * Get a fund by ID
     * @param fundId ID of the fund to retrieve
     * @return Fund object if found, null otherwise
     * @throws SQLException if a database error occurs
     */
    public Fund getFundById(int fundId) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        Fund fund = null;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "SELECT f.*, a.amc_name, c.category_name " +
                    "FROM mutual_funds f " +
                    "JOIN asset_management_companies a ON f.amc_id = a.amc_id " +
                    "JOIN fund_categories c ON f.category_id = c.category_id " +
                    "WHERE f.fund_id = ?";

            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, fundId);

            rs = stmt.executeQuery();

            if (rs.next()) {
                fund = mapResultSetToFund(rs);
                loadFundReturns(fund);
            }

            return fund;
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    /**
     * Get all funds
     * @return List of all funds
     * @throws SQLException if a database error occurs
     */
    public List<Fund> getAllFunds() throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Fund> funds = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "SELECT f.*, a.amc_name, c.category_name " +
                    "FROM mutual_funds f " +
                    "JOIN asset_management_companies a ON f.amc_id = a.amc_id " +
                    "JOIN fund_categories c ON f.category_id = c.category_id " +
                    "WHERE f.is_active = 1 " +
                    "ORDER BY f.fund_name";

            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                Fund fund = mapResultSetToFund(rs);
                funds.add(fund);
            }

            // Load all fund returns in a batch for efficiency
            for (Fund fund : funds) {
                loadFundReturns(fund);
            }

            return funds;
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    /**
     * Get funds by type
     * @param fundType Type of funds to retrieve
     * @return List of funds of the specified type
     * @throws SQLException if a database error occurs
     */
    public List<Fund> getFundsByType(String fundType) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Fund> funds = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "SELECT f.*, a.amc_name, c.category_name " +
                    "FROM mutual_funds f " +
                    "JOIN asset_management_companies a ON f.amc_id = a.amc_id " +
                    "JOIN fund_categories c ON f.category_id = c.category_id " +
                    "WHERE f.fund_type = ? AND f.is_active = 1 " +
                    "ORDER BY f.fund_name";

            stmt = conn.prepareStatement(sql);
            stmt.setString(1, fundType);

            rs = stmt.executeQuery();

            while (rs.next()) {
                Fund fund = mapResultSetToFund(rs);
                funds.add(fund);
            }

            // Load all fund returns in a batch for efficiency
            for (Fund fund : funds) {
                loadFundReturns(fund);
            }

            return funds;
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    /**
     * Search for funds by name or AMC
     * @param searchTerm Search term for fund name or AMC
     * @return List of matching funds
     * @throws SQLException if a database error occurs
     */
    public List<Fund> searchFunds(String searchTerm) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Fund> funds = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "SELECT f.*, a.amc_name, c.category_name " +
                    "FROM mutual_funds f " +
                    "JOIN asset_management_companies a ON f.amc_id = a.amc_id " +
                    "JOIN fund_categories c ON f.category_id = c.category_id " +
                    "WHERE (f.fund_name LIKE ? OR a.amc_name LIKE ?) AND f.is_active = 1 " +
                    "ORDER BY f.fund_name";

            stmt = conn.prepareStatement(sql);

            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);

            rs = stmt.executeQuery();

            while (rs.next()) {
                Fund fund = mapResultSetToFund(rs);
                funds.add(fund);
            }

            // Load all fund returns in a batch for efficiency
            for (Fund fund : funds) {
                loadFundReturns(fund);
            }

            return funds;
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    /**
     * Helper method to map a ResultSet row to a Fund object
     * @param rs ResultSet containing fund data
     * @return Populated Fund object
     * @throws SQLException if a database error occurs
     */
    private Fund mapResultSetToFund(ResultSet rs) throws SQLException {
        Fund fund = new Fund();

        fund.setFundId(rs.getInt("fund_id"));
        fund.setAmcId(rs.getInt("amc_id"));
        fund.setCategoryId(rs.getInt("category_id"));
        fund.setFundName(rs.getString("fund_name"));
        fund.setFundType(rs.getString("fund_type"));
        fund.setNav(rs.getDouble("nav"));
        fund.setMinInvestment(rs.getDouble("min_investment"));
        fund.setExpenseRatio(rs.getDouble("expense_ratio"));
        fund.setLaunchDate(rs.getDate("launch_date"));
        fund.setFundManager(rs.getString("fund_manager"));
        fund.setBenchmark(rs.getString("benchmark"));
        fund.setInvestmentObjective(rs.getString("investment_objective"));
        fund.setExitLoad(rs.getString("exit_load"));
        fund.setLockInPeriod(rs.getInt("lock_in_period"));
        fund.setFundSize(rs.getDouble("fund_size"));
        fund.setActive(rs.getBoolean("is_active"));
        fund.setCreatedAt(rs.getTimestamp("created_at"));
        fund.setUpdatedAt(rs.getTimestamp("updated_at"));

        // Add the joined fields
        fund.setAmcName(rs.getString("amc_name"));
        fund.setCategoryName(rs.getString("category_name"));

        return fund;
    }

    /**
     * Helper method to load fund returns for a fund
     * @param fund Fund object to load returns for
     * @throws SQLException if a database error occurs
     */
    private void loadFundReturns(Fund fund) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "SELECT time_period, return_percentage " +
                    "FROM fund_returns " +
                    "WHERE fund_id = ? " +
                    "ORDER BY as_of_date DESC";

            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, fund.getFundId());

            rs = stmt.executeQuery();

            while (rs.next()) {
                String timePeriod = rs.getString("time_period");
                double returnPercentage = rs.getDouble("return_percentage");

                if ("1Y".equals(timePeriod)) {
                    fund.setOneYearReturn(returnPercentage);
                } else if ("3Y".equals(timePeriod)) {
                    fund.setThreeYearReturn(returnPercentage);
                } else if ("5Y".equals(timePeriod)) {
                    fund.setFiveYearReturn(returnPercentage);
                }
            }
        } finally {
            DatabaseUtil.closeResources(rs, stmt, null);
        }
    }

    /**
     * All asset management companies, for drop-downs
     */
    public List<Fund.Option> getAmcOptions() throws SQLException {
        return loadOptions("SELECT amc_id, amc_name FROM asset_management_companies ORDER BY amc_name");
    }

    /**
     * All fund categories, for drop-downs
     */
    public List<Fund.Option> getCategoryOptions() throws SQLException {
        return loadOptions("SELECT category_id, category_name FROM fund_categories ORDER BY category_name");
    }

    private List<Fund.Option> loadOptions(String sql) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Fund.Option> options = new ArrayList<>();
        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            while (rs.next()) {
                options.add(new Fund.Option(rs.getInt(1), rs.getString(2)));
            }
            return options;
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }
}
