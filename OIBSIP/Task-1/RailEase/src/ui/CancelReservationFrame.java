package ui;

import dao.ReservationDAO;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import models.Reservation;
import utils.Validation;

/**
 * Cancel Reservation screen: fetch booking by PNR and confirm cancellation.
 */
public class CancelReservationFrame extends JFrame {

    private final DashboardFrame dashboardFrame;
    private final ReservationDAO reservationDAO;

    private UITheme.RoundedTextField pnrField;
    private JLabel pnrValue;
    private JLabel passengerValue;
    private JLabel trainValue;
    private JLabel classValue;
    private JLabel dateValue;
    private JLabel routeValue;
    private UITheme.RoundedButton cancelBtn;

    private Reservation loadedReservation;

    public CancelReservationFrame(DashboardFrame dashboardFrame) {
        this.dashboardFrame = dashboardFrame;
        this.reservationDAO = new ReservationDAO();

        setTitle("RailEase - Cancel Reservation");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(720, 600));
        setSize(760, 640);
        setLocationRelativeTo(dashboardFrame);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.LIGHT_BG);

        root.add(buildTopBar(), BorderLayout.NORTH);
        root.add(buildContent(), BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.NAVY_BLUE);
        topBar.setBorder(new EmptyBorder(12, 24, 12, 24));

        LogoPanel logo = new LogoPanel(true, false, 36);
        topBar.add(logo, BorderLayout.WEST);

        UITheme.RoundedButton backBtn = new UITheme.RoundedButton(
                "Back to Dashboard", UITheme.ROYAL_BLUE, UITheme.ROYAL_BLUE_HOVER, 10
        );
        backBtn.addActionListener(e -> dispose());
        topBar.add(backBtn, BorderLayout.EAST);

        return topBar;
    }

    private JPanel buildContent() {
        JPanel container = new JPanel(new BorderLayout(0, 20));
        container.setBackground(UITheme.LIGHT_BG);
        container.setBorder(new EmptyBorder(24, 32, 28, 32));

        // Fetch Card
        UITheme.RoundedPanel fetchCard = new UITheme.RoundedPanel(16, UITheme.WHITE);
        fetchCard.setLayout(new BorderLayout(12, 10));
        fetchCard.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Cancel Reservation");
        title.setFont(UITheme.TITLE_FONT);
        title.setForeground(UITheme.NAVY_BLUE);
        fetchCard.add(title, BorderLayout.NORTH);

        JPanel inputRow = new JPanel(new BorderLayout(12, 0));
        inputRow.setOpaque(false);

        pnrField = new UITheme.RoundedTextField();
        pnrField.setToolTipText("Enter PNR Number (e.g., RE12345678)");

        UITheme.RoundedButton fetchBtn = new UITheme.RoundedButton(
                "Fetch Booking", UITheme.ROYAL_BLUE, UITheme.ROYAL_BLUE_HOVER, 10
        );
        fetchBtn.addActionListener(e -> fetchBooking());

        inputRow.add(pnrField, BorderLayout.CENTER);
        inputRow.add(fetchBtn, BorderLayout.EAST);
        fetchCard.add(inputRow, BorderLayout.CENTER);

        container.add(fetchCard, BorderLayout.NORTH);

        // Details + Cancel Card
        UITheme.RoundedPanel detailsCard = new UITheme.RoundedPanel(16, UITheme.WHITE);
        detailsCard.setLayout(new BorderLayout(0, 18));
        detailsCard.setBorder(new EmptyBorder(22, 26, 22, 26));

        JLabel detailsTitle = new JLabel("Booking Summary");
        detailsTitle.setFont(UITheme.CARD_TITLE_FONT);
        detailsTitle.setForeground(UITheme.NAVY_BLUE);
        detailsCard.add(detailsTitle, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(6, 2, 16, 12));
        grid.setOpaque(false);

        pnrValue = createValueLabel("-");
        passengerValue = createValueLabel("-");
        trainValue = createValueLabel("-");
        classValue = createValueLabel("-");
        dateValue = createValueLabel("-");
        routeValue = createValueLabel("-");

        addDetailRow(grid, "PNR Number:", pnrValue);
        addDetailRow(grid, "Passenger Name:", passengerValue);
        addDetailRow(grid, "Train:", trainValue);
        addDetailRow(grid, "Class Type:", classValue);
        addDetailRow(grid, "Journey Date:", dateValue);
        addDetailRow(grid, "Source -> Destination:", routeValue);

        detailsCard.add(grid, BorderLayout.CENTER);

        JPanel bottomActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomActions.setOpaque(false);

        cancelBtn = new UITheme.RoundedButton(
                "Cancel Reservation", UITheme.DANGER_RED, UITheme.DANGER_RED_HOVER, 10
        );
        cancelBtn.setEnabled(false);
        cancelBtn.addActionListener(e -> cancelReservation());
        bottomActions.add(cancelBtn);

        detailsCard.add(bottomActions, BorderLayout.SOUTH);
        container.add(detailsCard, BorderLayout.CENTER);

        getRootPane().setDefaultButton(fetchBtn);
        return container;
    }

    private void addDetailRow(JPanel panel, String key, JLabel valueLabel) {
        JLabel keyLabel = new JLabel(key);
        keyLabel.setFont(UITheme.LABEL_FONT);
        keyLabel.setForeground(UITheme.MUTED_TEXT);
        panel.add(keyLabel);
        panel.add(valueLabel);
    }

    private JLabel createValueLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(UITheme.DARK_NAVY_TEXT);
        return lbl;
    }

    private void fetchBooking() {
        String pnr = pnrField.getText().trim();
        if (Validation.isNullOrEmpty(pnr)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a PNR number.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            pnrField.requestFocus();
            return;
        }

        try {
            Reservation r = reservationDAO.findByPNR(pnr);
            if (r == null) {
                clearLoadedBooking();
                JOptionPane.showMessageDialog(
                        this,
                        "PNR number '" + pnr + "' does not exist.",
                        "PNR Not Found",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            loadedReservation = r;
            pnrValue.setText(r.getPnrNumber());
            passengerValue.setText(r.getPassengerName() + " (" + r.getAge() + " yrs, " + r.getGender() + ")");
            trainValue.setText(r.getTrainNumber() + " - " + r.getTrainName());
            classValue.setText(r.getClassType());
            dateValue.setText(r.getJourneyDate());
            routeValue.setText(r.getSourceStation() + " -> " + r.getDestinationStation());
            cancelBtn.setEnabled(true);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Database error while fetching booking:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void cancelReservation() {
        if (loadedReservation == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel reservation " + loadedReservation.getPnrNumber() + "?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean deleted = reservationDAO.cancelByPNR(loadedReservation.getPnrNumber());
            if (deleted) {
                String cancelledPnr = loadedReservation.getPnrNumber();
                clearLoadedBooking();
                pnrField.setText("");
                if (dashboardFrame != null) {
                    dashboardFrame.refreshDashboardData();
                }
                JOptionPane.showMessageDialog(
                        this,
                        "Reservation " + cancelledPnr + " has been cancelled successfully.",
                        "Cancellation Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Reservation could not be cancelled. It may have already been removed.",
                        "Cancellation Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Database error while cancelling reservation:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void clearLoadedBooking() {
        loadedReservation = null;
        pnrValue.setText("-");
        passengerValue.setText("-");
        trainValue.setText("-");
        classValue.setText("-");
        dateValue.setText("-");
        routeValue.setText("-");
        cancelBtn.setEnabled(false);
    }
}
