package com.mutualfund.controller;

import com.mutualfund.dao.ReportDAO;
import com.mutualfund.model.Investor;
import com.mutualfund.model.Report;
import com.mutualfund.util.ReportGenerator;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.Date;

/**
 * Controller for generating and exporting reports
 */
public class ReportController {
    public static final String HOLDINGS = "Investor Holdings";
    public static final String PORTFOLIO = "Investor Portfolio";
    public static final String FUND_SUMMARY = "Fund Summary";
    public static final String TRANSACTIONS = "Transaction Summary";

    private final ReportDAO reportDAO;

    public ReportController() {
        this.reportDAO = new ReportDAO();
    }

    public static String[] getReportTypes() {
        return new String[]{HOLDINGS, PORTFOLIO, FUND_SUMMARY, TRANSACTIONS};
    }

    public Report getAllHoldings() throws SQLException {
        return reportDAO.getAllHoldings();
    }

    public Report getInvestorPortfolio(Investor investor) throws SQLException {
        if (investor == null) {
            throw new IllegalArgumentException("Please select an investor");
        }
        return reportDAO.getInvestorPortfolio(investor.getInvestorId(), investor.getFullName().trim());
    }

    public Report getFundSummary() throws SQLException {
        return reportDAO.getFundSummary();
    }

    public Report getTransactionSummary(Date from, Date to) throws SQLException {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Both dates are required");
        }
        if (from.after(to)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        // Include the whole end day
        Calendar c = Calendar.getInstance();
        c.setTime(to);
        c.set(Calendar.HOUR_OF_DAY, 23);
        c.set(Calendar.MINUTE, 59);
        c.set(Calendar.SECOND, 59);
        return reportDAO.getTransactionSummary(from, c.getTime());
    }

    public void exportToCsv(Report report, File file) throws IOException {
        if (report == null) {
            throw new IllegalArgumentException("Generate a report first");
        }
        ReportGenerator.writeCsv(report, file);
    }
}
