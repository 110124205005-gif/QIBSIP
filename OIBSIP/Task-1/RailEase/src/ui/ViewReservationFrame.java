package ui;

import dao.ReservationDAO;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import models.Reservation;
import utils.Validation;

/**
 * View Reservation screen to search and display booking details by PNR number.
 */
public class ViewReservationFrame extends JFrame {

    private final ReservationDAO reservationDAO;
    private UITheme.RoundedTextField pnrSearchField;

    private JLabel statusBadge;
    private JLabel pnrValue;
    private JLabel passengerValue;
    private JLabel trainValue;
    private JLabel classValue;
    private JLabel dateValue;
    private JLabel routeValue;
    private UITheme.RoundedPanel detailsCard;

    public ViewReservationFrame(JFrame parent) {
        this.reservationDAO = new ReservationDAO();

        setTitle("RailEase - View Reservation");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(720, 580));
        setSize(760, 620);
        setLocationRelativeTo(parent);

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

        // Search card
        UITheme.RoundedPanel searchCard = new UITheme.RoundedPanel(16, UITheme.WHITE);
        searchCard.setLayout(new BorderLayout(12, 10));
        searchCard.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Search Reservation by PNR");
        title.setFont(UITheme.TITLE_FONT);
        title.setForeground(UITheme.NAVY_BLUE);
        searchCard.add(title, BorderLayout.NORTH);

        JPanel searchRow = new JPanel(new BorderLayout(12, 0));
        searchRow.setOpaque(false);

        pnrSearchField = new UITheme.RoundedTextField();
        pnrSearchField.setToolTipText("Enter PNR Number (e.g., RE12345678)");

        UITheme.RoundedButton searchBtn = new UITheme.RoundedButton(
                "Search PNR", UITheme.ROYAL_BLUE, UITheme.ROYAL_BLUE_HOVER, 10
        );
        searchBtn.addActionListener(e -> searchReservation());

        searchRow.add(pnrSearchField, BorderLayout.CENTER);
        searchRow.add(searchBtn, BorderLayout.EAST);
        searchCard.add(searchRow, BorderLayout.CENTER);

        container.add(searchCard, BorderLayout.NORTH);

        // Details card
        detailsCard = new UITheme.RoundedPanel(16, UITheme.WHITE);
        detailsCard.setLayout(new BorderLayout(0, 16));
        detailsCard.setBorder(new EmptyBorder(22, 26, 22, 26));

        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setOpaque(false);

        JLabel detailsTitle = new JLabel("Booking Details");
        detailsTitle.setFont(UITheme.CARD_TITLE_FONT);
        detailsTitle.setForeground(UITheme.NAVY_BLUE);

        statusBadge = new JLabel("NO BOOKING LOADED");
        statusBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusBadge.setForeground(UITheme.MUTED_TEXT);

        cardHeader.add(detailsTitle, BorderLayout.WEST);
        cardHeader.add(statusBadge, BorderLayout.EAST);
        detailsCard.add(cardHeader, BorderLayout.NORTH);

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
        container.add(detailsCard, BorderLayout.CENTER);

        getRootPane().setDefaultButton(searchBtn);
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

    private void searchReservation() {
        String pnr = pnrSearchField.getText().trim();
        if (Validation.isNullOrEmpty(pnr)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a PNR number to search.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            pnrSearchField.requestFocus();
            return;
        }

        try {
            Reservation r = reservationDAO.findByPNR(pnr);
            if (r == null) {
                clearDetails();
                JOptionPane.showMessageDialog(
                        this,
                        "No reservation found for PNR: " + pnr,
                        "Not Found",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            statusBadge.setText("STATUS: CONFIRMED");
            statusBadge.setForeground(UITheme.SUCCESS_GREEN);
            pnrValue.setText(r.getPnrNumber());
            passengerValue.setText(r.getPassengerName() + " (" + r.getAge() + " yrs, " + r.getGender() + ")");
            trainValue.setText(r.getTrainNumber() + " - " + r.getTrainName());
            classValue.setText(r.getClassType());
            dateValue.setText(r.getJourneyDate());
            routeValue.setText(r.getSourceStation() + " -> " + r.getDestinationStation());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Database error while searching reservation:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void clearDetails() {
        statusBadge.setText("NO BOOKING LOADED");
        statusBadge.setForeground(UITheme.MUTED_TEXT);
        pnrValue.setText("-");
        passengerValue.setText("-");
        trainValue.setText("-");
        classValue.setText("-");
        dateValue.setText("-");
        routeValue.setText("-");
    }
}
