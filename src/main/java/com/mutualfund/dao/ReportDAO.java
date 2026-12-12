package com.mutualfund.dao;

import com.mutualfund.model.Report;
import com.mutualfund.util.DatabaseUtil;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;

/**
 * Data Access Object for aggregate / reporting queries.
 * Uses the v_investor_holdings view and the sp_investor_portfolio stored procedure.
 */
public class ReportDAO {

    /**
     * Holdings of every investor, valued at the current NAV
     */
    public Report getAllHoldings() throws SQLException {
        Report report = new Report("Investor Holdings",
                "Investor", "Fund", "Type", "Units", "NAV", "Invested", "Current Value", "Gain", "Gain %");
        String sql = "SELECT investor_name, fund_name, fund_type, units_held, current_nav, net_invested " +
                "FROM v_investor_holdings ORDER BY investor_name, fund_name";

        double totalInvested = 0, totalValue = 0;
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            while (rs.next()) {
                double units = rs.getDouble("units_held");
                double nav = rs.getDouble("current_nav");
                double invested = rs.getDouble("net_invested");
                double value = round2(units * nav);
                double gain = round2(value - invested);
                totalInvested += invested;
                totalValue += value;
                report.addRow(rs.getString("investor_name"), rs.getString("fund_name"), rs.getString("fund_type"),
                        round4(units), nav, invested, value, gain, percent(gain, invested));
            }
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
        report.setSummary(String.format("Total invested: %,.2f | Current value: %,.2f | Gain: %,.2f",
                totalInvested, totalValue, totalValue - totalInvested));
        return report;
    }

    /**
     * Portfolio of a single investor (calls the stored procedure)
     */
    public Report getInvestorPortfolio(int investorId, String investorName) throws SQLException {
        Report report = new Report("Portfolio - " + investorName,
                "Fund", "Type", "Units", "NAV", "Invested", "Current Value", "Gain", "Gain %");

        double totalInvested = 0, totalValue = 0;
        Connection conn = null;
        CallableStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareCall("{CALL sp_investor_portfolio(?)}");
            stmt.setInt(1, investorId);
            rs = stmt.executeQuery();
            while (rs.next()) {
                double invested = rs.getDouble("net_invested");
                double value = rs.getDouble("current_value");
                double gain = rs.getDouble("gain");
                totalInvested += invested;
                totalValue += value;
                report.addRow(rs.getString("fund_name"), rs.getString("fund_type"),
                        round4(rs.getDouble("units_held")), rs.getDouble("current_nav"),
                        invested, value, gain, percent(gain, invested));
            }
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException ignored) { }
            if (stmt != null) try { stmt.close(); } catch (SQLException ignored) { }
            DatabaseUtil.closeResources(null, null, conn);
        }
        report.setSummary(String.format("Total invested: %,.2f | Current value: %,.2f | Gain: %,.2f (%.2f%%)",
                totalInvested, totalValue, totalValue - totalInvested,
                percent(totalValue - totalInvested, totalInvested)));
        return report;
    }

    /**
     * Assets under management by fund, with investor count from holdings
     */
    public Report getFundSummary() throws SQLException {
        Report report = new Report("Fund Summary",
                "Fund", "AMC", "Type", "NAV", "Expense Ratio %", "AUM (Cr)", "Investors", "Units Held");
        String sql = "SELECT f.fund_name, a.amc_name, f.fund_type, f.nav, f.expense_ratio, f.fund_size, " +
                "COUNT(DISTINCT h.investor_id) AS investors, COALESCE(SUM(h.units_held), 0) AS units " +
                "FROM mutual_funds f " +
                "JOIN asset_management_companies a ON a.amc_id = f.amc_id " +
                "LEFT JOIN v_investor_holdings h ON h.fund_id = f.fund_id " +
                "WHERE f.is_active = 1 " +
                "GROUP BY f.fund_id, f.fund_name, a.amc_name, f.fund_type, f.nav, f.expense_ratio, f.fund_size " +
                "ORDER BY f.fund_size DESC";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            while (rs.next()) {
                report.addRow(rs.getString("fund_name"), rs.getString("amc_name"), rs.getString("fund_type"),
                        rs.getDouble("nav"), rs.getDouble("expense_ratio"),
                        round2(rs.getDouble("fund_size") / 1e7), rs.getInt("investors"), round4(rs.getDouble("units")));
            }
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
        return report;
    }

    /**
     * Transaction totals by type and status within a date range
     */
    public Report getTransactionSummary(Date from, Date to) throws SQLException {
        Report report = new Report("Transaction Summary",
                "Type", "Status", "Count", "Total Amount", "Total Units");
        String sql = "SELECT transaction_type, status, COUNT(*) AS cnt, SUM(amount) AS total_amount, " +
                "SUM(units) AS total_units FROM transactions " +
                "WHERE transaction_date BETWEEN ? AND ? " +
                "GROUP BY transaction_type, status ORDER BY transaction_type, status";

        double grandTotal = 0;
        int count = 0;
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setTimestamp(1, new Timestamp(from.getTime()));
            stmt.setTimestamp(2, new Timestamp(to.getTime()));
            rs = stmt.executeQuery();
            while (rs.next()) {
                int cnt = rs.getInt("cnt");
                double amount = rs.getDouble("total_amount");
                count += cnt;
                grandTotal += amount;
                report.addRow(rs.getString("transaction_type"), rs.getString("status"), cnt,
                        round2(amount), round4(rs.getDouble("total_units")));
            }
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
        report.setSummary(String.format("%d transactions | Total amount: %,.2f", count, grandTotal));
        return report;
    }

    private static double round2(double v) { return Math.round(v * 100.0) / 100.0; }
    private static double round4(double v) { return Math.round(v * 10000.0) / 10000.0; }
    private static double percent(double gain, double base) { return base == 0 ? 0 : round2(gain / base * 100); }
}
