package ui;

import dao.UserDAO;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import models.User;
import utils.Validation;

/**
 * Modern Login screen for RailEase.
 */
public class LoginFrame extends JFrame {

    private final UITheme.RoundedTextField usernameField;
    private final UITheme.RoundedPasswordField passwordField;
    private final JLabel errorLabel;
    private final UserDAO userDAO;

    public LoginFrame() {
        this.userDAO = new UserDAO();

        setTitle("RailEase - Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(520, 600));
        setSize(560, 640);
        setLocationRelativeTo(null);

        // Main background panel
        JPanel rootPanel = new JPanel(new GridBagLayout());
        rootPanel.setBackground(UITheme.LIGHT_BG);
        rootPanel.setBorder(new EmptyBorder(24, 24, 24, 24));

        // Centered login card
        UITheme.RoundedPanel card = new UITheme.RoundedPanel(18, UITheme.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(32, 36, 32, 36));
        card.setPreferredSize(new Dimension(430, 510));

        // Logo + Tagline
        LogoPanel logoPanel = new LogoPanel(false, true, 54);
        logoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(logoPanel);
        card.add(Box.createVerticalStrut(20));

        // Heading
        JLabel heading = new JLabel("Welcome Back");
        heading.setFont(UITheme.TITLE_FONT);
        heading.setForeground(UITheme.NAVY_BLUE);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(heading);

        JLabel subHeading = new JLabel("Sign in to manage railway reservations");
        subHeading.setFont(UITheme.SUBTITLE_FONT);
        subHeading.setForeground(UITheme.MUTED_TEXT);
        subHeading.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(subHeading);
        card.add(Box.createVerticalStrut(22));

        // Username
        JLabel userLabel = UITheme.createFieldLabel("Username");
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(userLabel);
        card.add(Box.createVerticalStrut(6));

        usernameField = new UITheme.RoundedTextField();
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(usernameField);
        card.add(Box.createVerticalStrut(14));

        // Password
        JLabel passLabel = UITheme.createFieldLabel("Password");
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(passLabel);
        card.add(Box.createVerticalStrut(6));

        passwordField = new UITheme.RoundedPasswordField();
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(passwordField);
        card.add(Box.createVerticalStrut(12));

        // Error message label
        errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(UITheme.DANGER_RED);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(12));

        // Login button
        UITheme.RoundedButton loginButton = new UITheme.RoundedButton(
                "Sign In", UITheme.ROYAL_BLUE, UITheme.ROYAL_BLUE_HOVER
        );
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.addActionListener(e -> handleLogin());
        card.add(loginButton);
        card.add(Box.createVerticalStrut(14));

        // Demo login helper bar
        UITheme.RoundedPanel demoBox = new UITheme.RoundedPanel(12, new Color(240, 249, 255), new Color(186, 230, 253));
        demoBox.setLayout(new BorderLayout(10, 4));
        demoBox.setBorder(new EmptyBorder(10, 14, 10, 14));
        demoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        demoBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel demoInfo = new JLabel("<html><b>Demo Account:</b> admin / admin123</html>");
        demoInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        demoInfo.setForeground(UITheme.NAVY_BLUE);

        UITheme.RoundedButton fillDemoBtn = new UITheme.RoundedButton(
                "Use Demo", UITheme.TEAL, UITheme.TEAL_HOVER, 8
        );
        fillDemoBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        fillDemoBtn.setBorder(new EmptyBorder(6, 12, 6, 12));
        fillDemoBtn.addActionListener(e -> {
            usernameField.setText("admin");
            passwordField.setText("admin123");
            errorLabel.setText(" ");
        });

        demoBox.add(demoInfo, BorderLayout.CENTER);
        demoBox.add(fillDemoBtn, BorderLayout.EAST);
        card.add(demoBox);

        rootPanel.add(card);
        setContentPane(rootPanel);
        getRootPane().setDefaultButton(loginButton);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (Validation.isNullOrEmpty(username)) {
            errorLabel.setText("Please enter your username.");
            usernameField.requestFocus();
            return;
        }
        if (Validation.isNullOrEmpty(password)) {
            errorLabel.setText("Please enter your password.");
            passwordField.requestFocus();
            return;
        }

        try {
            User user = userDAO.authenticate(username, password);
            if (user != null) {
                dispose();
                SwingUtilities.invokeLater(() -> new DashboardFrame(user).setVisible(true));
            } else {
                errorLabel.setText("Invalid username or password. Try admin / admin123.");
            }
        } catch (SQLException ex) {
            errorLabel.setText("Database error: unable to sign in.");
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to connect to database:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
