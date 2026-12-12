package com.mutualfund.view.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Card-style panel with a title bar, used as the base for every screen.
 * Content goes in the CENTER, actions in the toolbar on the right of the title.
 */
public class CustomPanel extends JPanel {
    public static final Color BACKGROUND = new Color(248, 249, 250);
    public static final Color PRIMARY = new Color(52, 152, 219);
    public static final Color TEXT = new Color(33, 37, 41);

    private final JPanel toolbar;
    private final JLabel subtitleLabel;

    public CustomPanel(String title) {
        this(title, null);
    }

    public CustomPanel(String title, String subtitle) {
        super(new BorderLayout(0, 12));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(TEXT);
        titles.add(titleLabel);

        subtitleLabel = new JLabel(subtitle == null ? " " : subtitle);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitleLabel.setForeground(Color.GRAY);
        titles.add(subtitleLabel);

        toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setOpaque(false);

        header.add(titles, BorderLayout.WEST);
        header.add(toolbar, BorderLayout.EAST);
        super.add(header, BorderLayout.NORTH);
    }

    /**
     * Add a component (button, search box...) to the header toolbar
     */
    public void addToolbarComponent(JComponent component) {
        toolbar.add(component);
    }

    public void setSubtitle(String text) {
        subtitleLabel.setText(text == null || text.isEmpty() ? " " : text);
    }

    /**
     * Put the main content of the screen in the panel body
     */
    public void setContent(JComponent content) {
        super.add(content, BorderLayout.CENTER);
    }

    /**
     * Put a footer (status line, totals) under the content
     */
    public void setFooter(JComponent footer) {
        super.add(footer, BorderLayout.SOUTH);
    }

    /**
     * Two-column label/field form used by the add/edit dialogs
     */
    public static JPanel createForm(String[] labels, JComponent[] fields) {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0;
            gbc.fill = GridBagConstraints.NONE;
            form.add(new JLabel(labels[i]), gbc);
            gbc.gridx = 1;
            gbc.weightx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            form.add(fields[i], gbc);
        }
        return form;
    }

    /**
     * Date picker based on a spinner (dd-MM-yyyy), no external library needed
     */
    public static JSpinner createDateSpinner(java.util.Date initial) {
        JSpinner spinner = new JSpinner(new SpinnerDateModel(
                initial == null ? new java.util.Date() : initial, null, null, java.util.Calendar.DAY_OF_MONTH));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd-MM-yyyy"));
        return spinner;
    }

    /**
     * Show an error from a controller/DAO in a consistent way
     */
    public static void showError(Component parent, Exception e) {
        String message = e instanceof IllegalArgumentException
                ? e.getMessage()
                : "Something went wrong: " + e.getMessage();
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
