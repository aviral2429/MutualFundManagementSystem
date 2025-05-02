package com.mutualfund.view;

import com.mutualfund.controller.FundController;
import com.mutualfund.controller.InvestmentController;
import com.mutualfund.controller.InvestorController;
import com.mutualfund.model.Fund;
import com.mutualfund.model.Investment;
import com.mutualfund.model.Investor;
import com.mutualfund.model.User;
import com.mutualfund.view.components.CustomButton;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Dashboard view for the application
 */
public class DashboardView extends JFrame {
    private User currentUser;
    private FundController fundController;
    private InvestorController investorController;
    private InvestmentController investmentController;

    private JPanel contentPanel;
    private JTable recentTransactionsTable;
    private DefaultTableModel transactionsModel;
    private JLabel fundCountLabel, investorCountLabel, transactionCountLabel, netAssetsLabel;

    /**
     * Constructor
     * @param user Current logged-in user
     */
    public DashboardView(User user) {
        this.currentUser = user;
        this.fundController = new FundController();
        this.investorController = new InvestorController();
        this.investmentController = new InvestmentController();

        initializeUI();
        loadDashboardData();
    }

    /**
     * Initialize the UI components
     */
    private void initializeUI() {
        setTitle("Mutual Fund Management System - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        // Create main panel
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Create header panel
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Create sidebar panel
        JPanel sidebarPanel = createSidebarPanel();
        mainPanel.add(sidebarPanel, BorderLayout.WEST);

        // Create content panel
        contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout());
        contentPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Initially load dashboard content
        loadDashboardContent();

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // Create footer panel
        JPanel footerPanel = createFooterPanel();
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        // Add main panel to the frame
        add(mainPanel);
    }

    /**
     * Create the header panel
     * @return Header panel
     */
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(52, 148, 230));
        headerPanel.setPreferredSize(new Dimension(getWidth(), 80));
        headerPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        // App title
        JLabel titleLabel = new JLabel("Mutual Fund Management System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        // User info and logout
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setOpaque(false);

        JLabel userLabel = new JLabel("Welcome, " + currentUser.getFullName() + " (" + currentUser.getRole() + ")");
        userLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        userLabel.setForeground(Color.WHITE);

        CustomButton logoutButton = new CustomButton("Logout");
        logoutButton.setBackground(new Color(240, 240, 240));
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout();
            }
        });

        userPanel.add(userLabel);
        userPanel.add(logoutButton);

        headerPanel.add(userPanel, BorderLayout.EAST);

        return headerPanel;
    }

    /**
     * Create the sidebar panel with navigation menu
     * @return Sidebar panel
     */
    private JPanel createSidebarPanel() {
        JPanel sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(new Color(233, 236, 239));
        sidebarPanel.setPreferredSize(new Dimension(220, getHeight()));
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        // Dashboard button
        JButton dashboardButton = createMenuButton("Dashboard", true);
        dashboardButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadDashboardContent();
            }
        });
        sidebarPanel.add(dashboardButton);

        // Funds button
        JButton fundsButton = createMenuButton("Mutual Funds", false);
        fundsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openFundsView();
            }
        });
        sidebarPanel.add(fundsButton);

        // Investors button
        JButton investorsButton = createMenuButton("Investors", false);
        investorsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openInvestorsView();
            }
        });
        sidebarPanel.add(investorsButton);

        // Transactions button
        JButton transactionsButton = createMenuButton("Transactions", false);
        transactionsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openTransactionsView();
            }
        });
        sidebarPanel.add(transactionsButton);

        // Reports button
        JButton reportsButton = createMenuButton("Reports", false);
        reportsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openReportsView();
            }
        });
        sidebarPanel.add(reportsButton);

        // Add admin-only buttons if user is admin
        if ("ADMIN".equals(currentUser.getRole())) {
            JButton usersButton = createMenuButton("User Management", false);
            usersButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    openUserManagementView();
                }
            });
            sidebarPanel.add(usersButton);
        }

        // Add filler to push everything to the top
        sidebarPanel.add(Box.createVerticalGlue());

        return sidebarPanel;
    }

    /**
     * Create a menu button with consistent styling
     * @param text Button text
     * @param isActive Whether the button is active
     * @return Styled button
     */
    private JButton createMenuButton(String text, boolean isActive) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(200, 40));
        button.setPreferredSize(new Dimension(200, 40));
        button.setFont(new Font("Arial", Font.BOLD, 14));

        if (isActive) {
            button.setBackground(new Color(52, 148, 230));
            button.setForeground(Color.WHITE);
        } else {
            button.setBackground(new Color(248, 249, 250));
            button.setForeground(new Color(52, 58, 64));
        }

        button.setFocusPainted(false);
        button.setMargin(new Insets(5, 10, 5, 10));
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        // Add some space between buttons
        JPanel wrapperPanel = new JPanel();
        wrapperPanel.setLayout(new BoxLayout(wrapperPanel, BoxLayout.Y_AXIS));
        wrapperPanel.setOpaque(false);
        wrapperPanel.add(button);
        wrapperPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        return button;
    }

    /**
     * Create the footer panel
     * @return Footer panel
     */
    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(new Color(52, 58, 64));
        footerPanel.setPreferredSize(new Dimension(getWidth(), 30));

        JLabel footerLabel = new JLabel("© 2025 Mutual Fund Management System");
        footerLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        footerLabel.setForeground(Color.WHITE);

        footerPanel.add(footerLabel);

        return footerPanel;
    }

    /**
     * Load the dashboard content into the content panel
     */
    private void loadDashboardContent() {
        contentPanel.removeAll();

        // Create dashboard components
        JPanel dashboardPanel = new JPanel(new BorderLayout(10, 20));
        dashboardPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Create statistics cards panel
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 20, 0));

        // Funds card
        JPanel fundsCard = createStatsCard("Total Funds", "0", new Color(52, 152, 219));
        fundCountLabel = (JLabel) ((JPanel)fundsCard.getComponent(0)).getComponent(1);
        statsPanel.add(fundsCard);

        // Investors card
        JPanel investorsCard = createStatsCard("Total Investors", "0", new Color(46, 204, 113));
        investorCountLabel = (JLabel) ((JPanel)investorsCard.getComponent(0)).getComponent(1);
        statsPanel.add(investorsCard);

        // Transactions card
        JPanel transactionsCard = createStatsCard("Transactions (Month)", "0", new Color(155, 89, 182));
        transactionCountLabel = (JLabel) ((JPanel)transactionsCard.getComponent(0)).getComponent(1);
        statsPanel.add(transactionsCard);

        // Net Assets card
        JPanel assetsCard = createStatsCard("Net Assets Under Management", "₹0", new Color(231, 76, 60));
        netAssetsLabel = (JLabel) ((JPanel)assetsCard.getComponent(0)).getComponent(1);
        statsPanel.add(assetsCard);

        dashboardPanel.add(statsPanel, BorderLayout.NORTH);

        // Create recent transactions panel
        JPanel transactionsPanel = new JPanel(new BorderLayout());
        transactionsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(20, 0, 0, 0),
                BorderFactory.createTitledBorder("Recent Transactions")
        ));

        // Create table model for transactions
        String[] columns = {"Date", "Investor", "Fund", "Type", "Amount (₹)", "Units", "Status"};
        transactionsModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        recentTransactionsTable = new JTable(transactionsModel);
        recentTransactionsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        recentTransactionsTable.setFont(new Font("Arial", Font.PLAIN, 12));
        recentTransactionsTable.setRowHeight(25);
        recentTransactionsTable.setGridColor(new Color(230, 230, 230));

        JScrollPane scrollPane = new JScrollPane(recentTransactionsTable);
        scrollPane.setPreferredSize(new Dimension(transactionsPanel.getWidth(), 300));

        transactionsPanel.add(scrollPane, BorderLayout.CENTER);

        dashboardPanel.add(transactionsPanel, BorderLayout.CENTER);

        // Create quick actions panel
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        actionsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(20, 0, 0, 0),
                BorderFactory.createTitledBorder("Quick Actions")
        ));

        // Add investor button
        CustomButton addInvestorButton = new CustomButton("Add New Investor");
        addInvestorButton.setIcon(UIManager.getIcon("FileView.fileIcon"));
        addInvestorButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Open add investor dialog
                JOptionPane.showMessageDialog(DashboardView.this,
                        "Add Investor functionality will be implemented here",
                        "Add Investor",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
        actionsPanel.add(addInvestorButton);

        // New transaction button
        CustomButton newTransactionButton = new CustomButton("New Transaction");
        newTransactionButton.setIcon(UIManager.getIcon("FileView.floppyDriveIcon"));
        newTransactionButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Open new transaction dialog
                JOptionPane.showMessageDialog(DashboardView.this,
                        "New Transaction functionality will be implemented here",
                        "New Transaction",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
        actionsPanel.add(newTransactionButton);

        // Generate report button
        CustomButton generateReportButton = new CustomButton("Generate Report");
        generateReportButton.setIcon(UIManager.getIcon("FileView.computerIcon"));
        generateReportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Open report generation dialog
                JOptionPane.showMessageDialog(DashboardView.this,
                        "Report Generation functionality will be implemented here",
                        "Generate Report",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
        actionsPanel.add(generateReportButton);

        dashboardPanel.add(actionsPanel, BorderLayout.SOUTH);

        contentPanel.add(dashboardPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    /**
     * Create a statistics card panel
     * @param title Card title
     * @param value Card value
     * @param color Card color
     * @return Card panel
     */
    private JPanel createStatsCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 24));
        valueLabel.setForeground(Color.WHITE);

        textPanel.add(titleLabel);
        textPanel.add(valueLabel);

        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }

    /**
     * Load dashboard data from the database
     */
    private void loadDashboardData() {
        try {
            // Load fund count
            List<Fund> funds = fundController.getAllFunds();
            fundCountLabel.setText(String.valueOf(funds.size()));

            // Load investor count
            List<Investor> investors = investorController.getAllInvestors();
            investorCountLabel.setText(String.valueOf(investors.size()));

            // Load transaction count for current month
            List<Investment> monthlyTransactions = investmentController.getRecentInvestments(100);
            transactionCountLabel.setText(String.valueOf(monthlyTransactions.size()));

            // Calculate total assets under management
            double totalAssets = 0;
            for (Fund fund : funds) {
                totalAssets += fund.getFundSize();
            }

            DecimalFormat formatter = new DecimalFormat("#,###.##");
            netAssetsLabel.setText("₹" + formatter.format(totalAssets));

            // Load recent transactions
            loadRecentTransactions();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading dashboard data: " + e.getMessage(),
                    "Data Loading Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    /**
     * Load recent transactions into the table
     */
    private void loadRecentTransactions() {
        try {
            // Clear existing data
            transactionsModel.setRowCount(0);

            // Get recent transactions (limit to 10)
            List<Investment> recentTransactions = investmentController.getRecentInvestments(10);

            // Format date and currency
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm");
            DecimalFormat currencyFormat = new DecimalFormat("#,###.##");

            // Add data to table
            for (Investment transaction : recentTransactions) {
                Object[] row = {
                        dateFormat.format(transaction.getTransactionDate()),
                        transaction.getInvestorName(),
                        transaction.getFundName(),
                        transaction.getTransactionType(),
                        currencyFormat.format(transaction.getAmount()),
                        String.format("%.4f", transaction.getUnits()),
                        transaction.getStatus()
                };
                transactionsModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading transaction data: " + e.getMessage(),
                    "Data Loading Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    /**
     * Open the Funds view
     */
    private void openFundsView() {
        JOptionPane.showMessageDialog(this,
                "Funds View will be implemented here",
                "Funds View",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Open the Investors view
     */
    private void openInvestorsView() {
        JOptionPane.showMessageDialog(this,
                "Investors View will be implemented here",
                "Investors View",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Open the Transactions view
     */
    private void openTransactionsView() {
        JOptionPane.showMessageDialog(this,
                "Transactions View will be implemented here",
                "Transactions View",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Open the Reports view
     */
    private void openReportsView() {
        JOptionPane.showMessageDialog(this,
                "Reports View will be implemented here",
                "Reports View",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Open the User Management view
     */
    private void openUserManagementView() {
        JOptionPane.showMessageDialog(this,
                "User Management View will be implemented here",
                "User Management",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Log out the current user
     */
    private void logout() {
        int option = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to log out?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);

        if (option == JOptionPane.YES_OPTION) {
            this.dispose();

            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    LoginView loginView = new LoginView();
                    loginView.setVisible(true);
                }
            });
        }
    }
}