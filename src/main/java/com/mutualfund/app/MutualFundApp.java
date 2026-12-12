package com.mutualfund.app;

import com.mutualfund.util.DatabaseUtil;
import com.mutualfund.view.LoginView;

import javax.swing.*;
import java.sql.Connection;

/**
 * Application entry point.
 * Checks the database connection, then opens the login screen.
 */
public class MutualFundApp {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // fall back to the default look and feel
        }

        SwingUtilities.invokeLater(() -> {
            if (!databaseReachable()) {
                return;
            }
            new LoginView().setVisible(true);
        });
    }

    private static boolean databaseReachable() {
        try {
            Connection conn = DatabaseUtil.getConnection();
            return conn != null && conn.isValid(5);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Could not connect to the database:\n" + e.getMessage() + "\n\n"
                            + "Check that MySQL is running, the schema is loaded, and the credentials in\n"
                            + "src/main/resources/config/database.properties (or the MF_DB_* environment\n"
                            + "variables) are correct.",
                    "Database connection failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}
