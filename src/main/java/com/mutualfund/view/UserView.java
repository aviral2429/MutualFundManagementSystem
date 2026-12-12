package com.mutualfund.view;

import com.mutualfund.controller.UserController;
import com.mutualfund.model.User;
import com.mutualfund.util.DateUtil;
import com.mutualfund.view.components.CustomButton;
import com.mutualfund.view.components.CustomPanel;
import com.mutualfund.view.components.CustomTable;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin-only screen to list staff users, add new ones and reset passwords
 */
public class UserView extends CustomPanel {
    private static final String[] COLUMNS = {"ID", "Username", "Full Name", "Email", "Role", "Last Login", "Status"};
    private static final String[] ROLES = {"ADMIN", "MANAGER", "AGENT", "VIEWER"};

    private final UserController userController = new UserController();
    private final CustomTable table = new CustomTable(COLUMNS);

    public UserView(User admin) {
        super("User Management", "Staff accounts and roles");

        CustomButton addButton = new CustomButton("Add User");
        addButton.addActionListener(e -> addUser());
        CustomButton resetButton = new CustomButton("Reset Password");
        resetButton.addActionListener(e -> resetPassword());
        addToolbarComponent(addButton);
        addToolbarComponent(resetButton);

        table.getColumnModel().getColumn(0).setMaxWidth(50);
        setContent(table.inScrollPane());
        loadUsers();
    }

    private void loadUsers() {
        try {
            List<Object[]> rows = new ArrayList<>();
            for (User u : userController.getAllUsers()) {
                rows.add(new Object[]{u.getUserId(), u.getUsername(), u.getFullName(), u.getEmail(), u.getRole(),
                        DateUtil.formatDateTime(u.getLastLogin()), u.isActive() ? "Active" : "Inactive"});
            }
            table.setRows(rows);
            setSubtitle(rows.size() + " users");
        } catch (Exception e) {
            showError(this, e);
        }
    }

    private void addUser() {
        JTextField username = new JTextField(18);
        JTextField fullName = new JTextField();
        JTextField email = new JTextField();
        JComboBox<String> role = new JComboBox<>(ROLES);
        role.setSelectedItem("AGENT");
        JPasswordField password = new JPasswordField();

        JPanel form = createForm(new String[]{"Username*", "Full name*", "Email*", "Role*", "Password* (min 8)"},
                new JComponent[]{username, fullName, email, role, password});
        while (true) {
            if (JOptionPane.showConfirmDialog(this, form, "Add User", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
            try {
                String pwd = new String(password.getPassword());
                if (pwd.length() < 8) throw new IllegalArgumentException("Password must be at least 8 characters");
                if (userController.getUserByUsername(username.getText().trim()) != null) {
                    throw new IllegalArgumentException("Username already exists");
                }
                User u = new User(username.getText().trim(), LoginView.hashPassword(pwd), fullName.getText().trim(),
                        email.getText().trim(), (String) role.getSelectedItem());
                userController.addUser(u);
                loadUsers();
                return;
            } catch (Exception ex) {
                showError(this, ex);
            }
        }
    }

    private void resetPassword() {
        try {
            Object id = table.getSelectedValue(0);
            if (id == null) throw new IllegalArgumentException("Select a user first");
            JPasswordField password = new JPasswordField(18);
            if (JOptionPane.showConfirmDialog(this, password, "New password (min 8 characters)",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
            String pwd = new String(password.getPassword());
            if (pwd.length() < 8) throw new IllegalArgumentException("Password must be at least 8 characters");
            userController.updatePassword((Integer) id, LoginView.hashPassword(pwd));
            JOptionPane.showMessageDialog(this, "Password updated.", "Done", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            showError(this, e);
        }
    }
}
