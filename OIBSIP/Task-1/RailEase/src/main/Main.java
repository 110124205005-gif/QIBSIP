package main;

import database.DatabaseConnection;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import ui.LoginFrame;
import ui.UITheme;

/**
 * Entry point for RailEase - Online Railway Reservation System.
 */
public class Main {

    public static void main(String[] args) {
        UITheme.applySystemLookAndFeel();

        try {
            DatabaseConnection.initialize();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Failed to initialize SQLite database (database/railease.db):\n" + ex.getMessage(),
                    "RailEase Startup Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
