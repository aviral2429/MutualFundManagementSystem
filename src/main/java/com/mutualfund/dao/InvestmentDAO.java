package com.mutualfund.dao;

import com.mutualfund.model.Investment;
import com.mutualfund.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Data Access Object for investment transactions (table: transactions)
 */
public class InvestmentDAO {

    private static final String BASE_SELECT =
            "SELECT t.*, CONCAT(i.first_name, ' ', i.last_name) AS investor_name, " +
            "f.fund_name, f.fund_type, u.username AS created_by_username " +
            "FROM transactions t " +
            "JOIN investors i ON t.investor_id = i.investor_id " +
            "JOIN mutual_funds f ON t.fund_id = f.fund_id " +
            "LEFT JOIN users u ON t.created_by = u.user_id ";

    /**
     * Insert a new transaction
     * @return generated transaction ID
     */
    public int addInvestment(Investment investment) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            String sql = "INSERT INTO transactions (investor_id, fund_id, transaction_type, amount, units, nav, " +
                    "transaction_date, status, payment_mode, payment_reference, transaction_charges, gst, " +
                    "total_amount, created_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            int i = 1;
            stmt.setInt(i++, investment.getInvestorId());
            stmt.setInt(i++, investment.getFundId());
            stmt.setString(i++, investment.getTransactionType());
            stmt.setDouble(i++, investment.getAmount());
            stmt.setDouble(i++, investment.getUnits());
            stmt.setDouble(i++, investment.getNav());
            stmt.setTimestamp(i++, new Timestamp(investment.getTransactionDate().getTime()));
            stmt.setString(i++, investment.getStatus());
            stmt.setString(i++, investment.getPaymentMode());
            stmt.setString(i++, investment.getPaymentReference());
            stmt.setDouble(i++, investment.getTransactionCharges());
            stmt.setDouble(i++, investment.getGst());
            stmt.setDouble(i++, investment.getAmount() + investment.getTransactionCharges() + investment.getGst());
            if (investment.getCreatedBy() > 0) {
                stmt.setInt(i++, investment.getCreatedBy());
            } else {
                stmt.setNull(i++, Types.INTEGER);
            }

            if (stmt.executeUpdate() == 0) {
                throw new SQLException("Creating transaction failed, no rows affected.");
            }

            rs = stmt.getGeneratedKeys();
            if (!rs.next()) {
                throw new SQLException("Creating transaction failed, no ID obtained.");
            }
            int id = rs.getInt(1);
            investment.setTransactionId(id);
            return id;
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    /**
     * Change the status of a transaction (e.g. PENDING -> COMPLETED)
     */
    public boolean updateTransactionStatus(int transactionId, String newStatus) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement("UPDATE transactions SET status = ? WHERE transaction_id = ?");
            stmt.setString(1, newStatus);
            stmt.setInt(2, transactionId);
            return stmt.executeUpdate() > 0;
        } finally {
            DatabaseUtil.closeResources(null, stmt, conn);
        }
    }

    public Investment getInvestmentById(int transactionId) throws SQLException {
        List<Investment> list = query(BASE_SELECT + "WHERE t.transaction_id = ?", transactionId);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<Investment> getInvestmentsByInvestor(int investorId) throws SQLException {
        return query(BASE_SELECT + "WHERE t.investor_id = ? ORDER BY t.transaction_date DESC", investorId);
    }

    public List<Investment> getInvestmentsByFund(int fundId) throws SQLException {
        return query(BASE_SELECT + "WHERE t.fund_id = ? ORDER BY t.transaction_date DESC", fundId);
    }

    public List<Investment> getInvestmentsByDateRange(Date startDate, Date endDate) throws SQLException {
        return query(BASE_SELECT + "WHERE t.transaction_date BETWEEN ? AND ? ORDER BY t.transaction_date DESC",
                new Timestamp(startDate.getTime()), new Timestamp(endDate.getTime()));
    }

    public List<Investment> getRecentInvestments(int limit) throws SQLException {
        return query(BASE_SELECT + "ORDER BY t.transaction_date DESC, t.transaction_id DESC LIMIT ?", limit);
    }

    public List<Investment> getAllInvestments() throws SQLException {
        return query(BASE_SELECT + "ORDER BY t.transaction_date DESC, t.transaction_id DESC");
    }

    /**
     * Units an investor currently holds in a fund (completed transactions only).
     * Used to stop redemptions larger than the holding.
     */
    public double getUnitsHeld(int investorId, int fundId) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(
                    "SELECT COALESCE(SUM(CASE WHEN transaction_type IN ('PURCHASE','SWITCH_IN','DIVIDEND') " +
                    "THEN units ELSE -units END), 0) FROM transactions " +
                    "WHERE investor_id = ? AND fund_id = ? AND status = 'COMPLETED'");
            stmt.setInt(1, investorId);
            stmt.setInt(2, fundId);
            rs = stmt.executeQuery();
            return rs.next() ? rs.getDouble(1) : 0;
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    private List<Investment> query(String sql, Object... params) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Investment> result = new ArrayList<>();
        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(sql);
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            rs = stmt.executeQuery();
            while (rs.next()) {
                result.add(mapResultSetToInvestment(rs));
            }
            return result;
        } finally {
            DatabaseUtil.closeResources(rs, stmt, conn);
        }
    }

    private Investment mapResultSetToInvestment(ResultSet rs) throws SQLException {
        Investment inv = new Investment();
        inv.setTransactionId(rs.getInt("transaction_id"));
        inv.setInvestorId(rs.getInt("investor_id"));
        inv.setFundId(rs.getInt("fund_id"));
        inv.setTransactionType(rs.getString("transaction_type"));
        inv.setAmount(rs.getDouble("amount"));
        inv.setUnits(rs.getDouble("units"));
        inv.setNav(rs.getDouble("nav"));
        inv.setTransactionDate(rs.getTimestamp("transaction_date"));
        inv.setStatus(rs.getString("status"));
        inv.setPaymentMode(rs.getString("payment_mode"));
        inv.setPaymentReference(rs.getString("payment_reference"));
        inv.setTransactionCharges(rs.getDouble("transaction_charges"));
        inv.setGst(rs.getDouble("gst"));
        inv.setTotalAmount(rs.getDouble("total_amount"));
        inv.setCreatedBy(rs.getInt("created_by"));
        inv.setCreatedAt(rs.getTimestamp("created_at"));
        inv.setInvestorName(rs.getString("investor_name"));
        inv.setFundName(rs.getString("fund_name"));
        inv.setFundType(rs.getString("fund_type"));
        inv.setCreatedByUsername(rs.getString("created_by_username"));
        return inv;
    }
}
