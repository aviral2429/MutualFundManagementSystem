package com.mutualfund.view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Custom button with modern styling and hover effects
 */
public class CustomButton extends JButton {
    private Color normalColor = new Color(52, 152, 219);
    private Color hoverColor = new Color(41, 128, 185);
    private Color textColor = Color.WHITE;

    /**
     * Constructor with button text
     * @param text Button text
     */
    public CustomButton(String text) {
        super(text);
        setupButton();
    }

    /**
     * Constructor with button text and icon
     * @param text Button text
     * @param icon Button icon
     */
    public CustomButton(String text, Icon icon) {
        super(text, icon);
        setupButton();
    }

    /**
     * Setup button styling and effects
     */
    private void setupButton() {
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(true);
        setBackground(normalColor);
        setForeground(textColor);
        setFont(new Font("Arial", Font.BOLD, 14));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(10, 15, 10, 15));

        // Add hover effect
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(normalColor);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                setBackground(hoverColor.darker());
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                setBackground(hoverColor);
            }
        });
    }

    /**
     * Set custom button colors
     * @param normalColor Normal button color
     * @param hoverColor Hover button color
     * @param textColor Button text color
     */
    public void setColors(Color normalColor, Color hoverColor, Color textColor) {
        this.normalColor = normalColor;
        this.hoverColor = hoverColor;
        this.textColor = textColor;
        setBackground(normalColor);
        setForeground(textColor);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Paint background
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

        // Paint icon and text
        super.paintComponent(g2);
        g2.dispose();
    }
}