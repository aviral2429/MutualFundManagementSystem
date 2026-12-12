package com.mutualfund.view;

import com.mutualfund.controller.UserController;
import com.mutualfund.model.User;
import com.mutualfund.view.components.CustomButton;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Login view for the application
 */
public class LoginView extends JFrame {
    private UserController userController;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;

    /**
     * Constructor
     */
    public LoginView() {
        userController = new UserController();
        initializeUI();
    }

    /**
     * Initialize the UI components
     */
    private void initializeUI() {
        setTitle("Mutual Fund Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 350);
        setLocationRelativeTo(null);

        // Create main panel with gradient background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                Color color1 = new Color(52, 148, 230);
                Color color2 = new Color(236, 110, 173);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        mainPanel.setLayout(new BorderLayout());

        // Create logo panel
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        logoPanel.setOpaque(false);

        JLabel logoLabel = new JLabel("Mutual Fund Management");
        logoLabel.setFont(new Font("Arial", Font.BOLD, 24));
        logoLabel.setForeground(Color.WHITE);
        logoPanel.add(logoLabel);

        // Create form panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 10, 5, 10);

        // Username field
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setForeground(Color.WHITE);
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(usernameLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        formPanel.add(usernameField, gbc);

        // Password field
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setForeground(Color.WHITE);
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 14));
        passwordField = new JPasswordField(20);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(passwordLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        formPanel.add(passwordField, gbc);

        // Login button
        CustomButton loginButton = new CustomButton("Login");
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                attemptLogin();
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 10, 5, 10);
        formPanel.add(loginButton, gbc);

        // Status label
        statusLabel = new JLabel(" ");
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        formPanel.add(statusLabel, gbc);

        // Add panels to the main panel
        mainPanel.add(logoPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Create a default user if none exists
        createDefaultUserIfNeeded();

        // Add main panel to the frame
        add(mainPanel);
    }

    /**
     * Attempt to log in with the provided credentials
     */
    private void attemptLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.trim().isEmpty() || password.trim().isEmpty()) {
            statusLabel.setText("Please enter both username and password.");
            return;
        }

        try {
            // Hash the password
            String hashedPassword = hashPassword(password);

            // Attempt to authenticate
            User user = userController.authenticate(username, hashedPassword);

            if (user != null) {
                // Login successful
                JOptionPane.showMessageDialog(this,
                        "Login successful! Welcome, " + user.getFullName(),
                        "Login Success",
                        JOptionPane.INFORMATION_MESSAGE);

                // Open the main dashboard
                openDashboard(user);
            } else {
                // Login failed
                statusLabel.setText("Invalid username or password. Please try again.");
                passwordField.setText("");
            }
        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Open the dashboard view
     * @param user User who logged in
     */
    private void openDashboard(User user) {
        this.dispose(); // Close the login window

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                DashboardView dashboard = new DashboardView(user);
                dashboard.setVisible(true);
            }
        });
    }

    /**
     * Create a default admin user if no users exist in the system
     */
    private void createDefaultUserIfNeeded() {
        try {
            if (userController.getAllUsers().isEmpty()) {
                // Create a default admin user
                User admin = new User();
                admin.setUsername("admin");
                admin.setPasswordHash(hashPassword("admin"));
                admin.setFullName("System Administrator");
                admin.setEmail("admin@mutualfund.com");
                admin.setRole("ADMIN");

                userController.addUser(admin);
                System.out.println("Default admin user created.");

                // Also create a default manager user
                User manager = new User();
                manager.setUsername("manager");
                manager.setPasswordHash(hashPassword("manager"));
                manager.setFullName("Fund Manager");
                manager.setEmail("manager@mutualfund.com");
                manager.setRole("MANAGER");

                userController.addUser(manager);
                System.out.println("Default manager user created.");
            }
        } catch (Exception e) {
            System.err.println("Error creating default users: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Hash a password using SHA-256
     * @param password Password to hash
     * @return Hashed password
     */
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    /**
     * Main method to start the application
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        try {
            // Set the look and feel to the system look and feel
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                LoginView loginView = new LoginView();
                loginView.setVisible(true);
            }
        });
    }
}