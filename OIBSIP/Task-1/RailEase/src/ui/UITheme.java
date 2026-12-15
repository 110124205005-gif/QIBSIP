package ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Centralized theme constants and modern Swing UI components for RailEase.
 */
public class UITheme {

    // Color Palette
    public static final Color NAVY_BLUE = new Color(15, 41, 66);        // #0F2942 Primary
    public static final Color ROYAL_BLUE = new Color(30, 86, 160);      // #1E56A0 Secondary
    public static final Color ROYAL_BLUE_HOVER = new Color(23, 70, 134);
    public static final Color LIGHT_BG = new Color(244, 247, 251);      // #F4F7FB Background
    public static final Color WHITE = Color.WHITE;
    public static final Color TEAL = new Color(13, 148, 136);           // #0D9488 Accent
    public static final Color TEAL_HOVER = new Color(15, 118, 110);
    public static final Color DARK_NAVY_TEXT = new Color(15, 23, 42);   // #0F172A Text
    public static final Color MUTED_TEXT = new Color(100, 116, 139);    // #64748B
    public static final Color BORDER_COLOR = new Color(203, 213, 225);  // #CBD5E1
    public static final Color DANGER_RED = new Color(220, 38, 38);      // #DC2626
    public static final Color DANGER_RED_HOVER = new Color(185, 28, 28);
    public static final Color SUCCESS_GREEN = new Color(22, 163, 74);   // #16A34A
    public static final Color SIDEBAR_ACTIVE = new Color(30, 86, 160);
    public static final Color SIDEBAR_HOVER = new Color(24, 58, 92);

    // Typography
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font CARD_TITLE_FONT = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font INPUT_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font STAT_NUMBER_FONT = new Font("Segoe UI", Font.BOLD, 34);

    public static void applySystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }

    public static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(DARK_NAVY_TEXT);
        return label;
    }

    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(INPUT_FONT);
        comboBox.setBackground(WHITE);
        comboBox.setForeground(DARK_NAVY_TEXT);
        comboBox.setPreferredSize(new Dimension(260, 40));
    }

    /**
     * Rounded card container with subtle border.
     */
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private Color bgColor;
        private Color borderColor;

        public RoundedPanel(int radius, Color bgColor) {
            this(radius, bgColor, BORDER_COLOR);
        }

        public RoundedPanel(int radius, Color bgColor, Color borderColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        public void setBgColor(Color bgColor) {
            this.bgColor = bgColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1f, getHeight() - 1f, radius, radius));
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2f, getHeight() - 2f, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Modern rounded button with hover effect.
     */
    public static class RoundedButton extends JButton {
        private final Color baseColor;
        private final Color hoverColor;
        private final int radius;
        private boolean hovered = false;

        public RoundedButton(String text, Color baseColor, Color hoverColor) {
            this(text, baseColor, hoverColor, 12);
        }

        public RoundedButton(String text, Color baseColor, Color hoverColor, int radius) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            this.radius = radius;
            setFont(BUTTON_FONT);
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 20, 10, 20));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = isEnabled() ? (hovered ? hoverColor : baseColor) : new Color(148, 163, 184);
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Rounded JTextField with clean padding and focus highlight.
     */
    public static class RoundedTextField extends JTextField {
        private final int radius = 10;

        public RoundedTextField() {
            setFont(INPUT_FONT);
            setForeground(DARK_NAVY_TEXT);
            setOpaque(false);
            setBorder(new EmptyBorder(8, 12, 8, 12));
            setPreferredSize(new Dimension(260, 40));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isEditable() ? WHITE : new Color(241, 245, 249));
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1f, getHeight() - 1f, radius, radius));
            g2.setColor(hasFocus() ? ROYAL_BLUE : BORDER_COLOR);
            g2.setStroke(new BasicStroke(hasFocus() ? 1.6f : 1f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2f, getHeight() - 2f, radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Rounded JPasswordField with clean padding and focus highlight.
     */
    public static class RoundedPasswordField extends JPasswordField {
        private final int radius = 10;

        public RoundedPasswordField() {
            setFont(INPUT_FONT);
            setForeground(DARK_NAVY_TEXT);
            setOpaque(false);
            setBorder(new EmptyBorder(8, 12, 8, 12));
            setPreferredSize(new Dimension(260, 40));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(WHITE);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1f, getHeight() - 1f, radius, radius));
            g2.setColor(hasFocus() ? ROYAL_BLUE : BORDER_COLOR);
            g2.setStroke(new BasicStroke(hasFocus() ? 1.6f : 1f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2f, getHeight() - 2f, radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
