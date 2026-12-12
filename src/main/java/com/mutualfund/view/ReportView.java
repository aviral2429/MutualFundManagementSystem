package com.mutualfund.view;

import com.mutualfund.controller.InvestorController;
import com.mutualfund.controller.ReportController;
import com.mutualfund.model.Investor;
import com.mutualfund.model.Report;
import com.mutualfund.model.User;
import com.mutualfund.util.DateUtil;
import com.mutualfund.view.components.CustomButton;
import com.mutualfund.view.components.CustomPanel;
import com.mutualfund.view.components.CustomTable;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.Date;

/**
 * Reports screen: holdings, single-investor portfolio, fund summary and
 * transaction summary, each exportable to CSV.
 */
public class ReportView extends CustomPanel {
    private final ReportController reportController = new ReportController();
    private final JComboBox<String> reportType = new JComboBox<>(ReportController.getReportTypes());
    private final JComboBox<Investor> investorBox = new JComboBox<>();
    private final JSpinner fromDate = createDateSpinner(DateUtil.daysAgo(365));
    private final JSpinner toDate = createDateSpinner(new Date());
    private final CustomTable table = new CustomTable(new String[]{"Select a report and click Generate"});
    private final JLabel summaryLabel = new JLabel(" ");
    private Report currentReport;

    public ReportView(User user) {
        super("Reports", "Generate portfolio and business reports, export to CSV");

        try {
            for (Investor i : new InvestorController().getAllInvestors()) {
                investorBox.addItem(i);
            }
        } catch (Exception e) {
            showError(this, e);
        }

        JPanel options = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        options.setOpaque(false);
        options.add(new JLabel("Report:"));
        options.add(reportType);
        JLabel investorLabel = new JLabel("Investor:");
        options.add(investorLabel);
        options.add(investorBox);
        JLabel fromLabel = new JLabel("From:");
        JLabel toLabel = new JLabel("To:");
        options.add(fromLabel);
        options.add(fromDate);
        options.add(toLabel);
        options.add(toDate);

        CustomButton generateButton = new CustomButton("Generate");
        generateButton.addActionListener(e -> generate());
        CustomButton exportButton = new CustomButton("Export CSV");
        exportButton.setColors(new Color(39, 174, 96), new Color(30, 132, 73), Color.WHITE);
        exportButton.addActionListener(e -> exportCsv(this, currentReport));
        options.add(generateButton);
        options.add(exportButton);

        Runnable toggle = () -> {
            String type = (String) reportType.getSelectedItem();
            boolean portfolio = ReportController.PORTFOLIO.equals(type);
            boolean dated = ReportController.TRANSACTIONS.equals(type);
            investorLabel.setVisible(portfolio);
            investorBox.setVisible(portfolio);
            fromLabel.setVisible(dated);
            fromDate.setVisible(dated);
            toLabel.setVisible(dated);
            toDate.setVisible(dated);
            options.revalidate();
        };
        reportType.addActionListener(e -> toggle.run());
        toggle.run();

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        body.add(options, BorderLayout.NORTH);
        body.add(table.inScrollPane(), BorderLayout.CENTER);
        setContent(body);

        summaryLabel.setBorder(new EmptyBorder(6, 4, 0, 4));
        summaryLabel.setFont(new Font("Arial", Font.BOLD, 13));
        setFooter(summaryLabel);
    }

    private void generate() {
        try {
            String type = (String) reportType.getSelectedItem();
            Report report;
            if (ReportController.HOLDINGS.equals(type)) {
                report = reportController.getAllHoldings();
            } else if (ReportController.PORTFOLIO.equals(type)) {
                report = reportController.getInvestorPortfolio((Investor) investorBox.getSelectedItem());
            } else if (ReportController.FUND_SUMMARY.equals(type)) {
                report = reportController.getFundSummary();
            } else {
                report = reportController.getTransactionSummary((Date) fromDate.getValue(), (Date) toDate.getValue());
            }
            show(report);
        } catch (Exception e) {
            showError(this, e);
        }
    }

    private void show(Report report) {
        currentReport = report;
        table.setColumns(report.getColumns());
        table.setRows(report.getRows());
        setSubtitle(report.getTitle() + " - " + report.getRowCount() + " rows, generated "
                + DateUtil.formatDateTime(report.getGeneratedAt()));
        summaryLabel.setText(report.getSummary() == null ? " " : report.getSummary());
    }

    /**
     * Save a report as CSV via a file chooser
     */
    static void exportCsv(Component parent, Report report) {
        if (report == null) {
            JOptionPane.showMessageDialog(parent, "Generate a report first.", "Export", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(report.getTitle().replaceAll("[^A-Za-z0-9 _-]", "").replace(' ', '_') + ".csv"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }
        try {
            new ReportController().exportToCsv(report, file);
            JOptionPane.showMessageDialog(parent, "Saved to " + file.getAbsolutePath(), "Export",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            showError(parent, e);
        }
    }

    /**
     * Show a report in a modal dialog (used for a single investor's portfolio)
     */
    public static void showReportDialog(Component parent, Report report) {
        CustomTable t = new CustomTable(report.getColumns());
        t.setRows(report.getRows());
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        JScrollPane sp = t.inScrollPane();
        sp.setPreferredSize(new Dimension(820, 260));
        panel.add(sp, BorderLayout.CENTER);
        JLabel summary = new JLabel(report.getSummary() == null ? " " : report.getSummary());
        summary.setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(summary, BorderLayout.SOUTH);

        Object[] options = {"Export CSV", "Close"};
        int choice = JOptionPane.showOptionDialog(parent, panel, report.getTitle(), JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, options, options[1]);
        if (choice == 0) {
            exportCsv(parent, report);
        }
    }
}
