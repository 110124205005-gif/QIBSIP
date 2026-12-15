package ui;

import dao.ReservationDAO;
import dao.TrainDAO;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import models.Reservation;
import models.Train;
import utils.PNRGenerator;
import utils.Validation;

/**
 * Train Reservation screen for booking new tickets.
 */
public class ReservationFrame extends JFrame {

    private final DashboardFrame dashboardFrame;
    private final TrainDAO trainDAO;
    private final ReservationDAO reservationDAO;
    private final Map<String, Train> trainMap = new HashMap<>();

    private UITheme.RoundedTextField passengerNameField;
    private UITheme.RoundedTextField ageField;
    private JComboBox<String> genderCombo;
    private JComboBox<String> trainNumberCombo;
    private UITheme.RoundedTextField trainNameField;
    private JComboBox<String> classTypeCombo;
    private UITheme.RoundedTextField journeyDateField;
    private UITheme.RoundedTextField sourceStationField;
    private UITheme.RoundedTextField destinationStationField;

    public ReservationFrame(DashboardFrame dashboardFrame) {
        this.dashboardFrame = dashboardFrame;
        this.trainDAO = new TrainDAO();
        this.reservationDAO = new ReservationDAO();

        setTitle("RailEase - Book Ticket");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(760, 680));
        setSize(820, 720);
        setLocationRelativeTo(dashboardFrame);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.LIGHT_BG);

        root.add(buildTopBar(), BorderLayout.NORTH);
        root.add(buildFormContainer(), BorderLayout.CENTER);

        setContentPane(root);
        loadTrains();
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

    private JScrollPane buildFormContainer() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UITheme.LIGHT_BG);
        wrapper.setBorder(new EmptyBorder(24, 28, 24, 28));

        UITheme.RoundedPanel card = new UITheme.RoundedPanel(18, UITheme.WHITE);
        card.setLayout(new BorderLayout(0, 18));
        card.setBorder(new EmptyBorder(26, 30, 26, 30));
        card.setPreferredSize(new Dimension(700, 560));

        // Card header
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Book a Train Ticket");
        title.setFont(UITheme.TITLE_FONT);
        title.setForeground(UITheme.NAVY_BLUE);

        JLabel subtitle = new JLabel("Fill in passenger and journey details. PNR is generated automatically.");
        subtitle.setFont(UITheme.SUBTITLE_FONT);
        subtitle.setForeground(UITheme.MUTED_TEXT);

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        card.add(header, BorderLayout.NORTH);

        // Form Grid
        JPanel form = new JPanel(new GridLayout(5, 2, 18, 14));
        form.setOpaque(false);

        passengerNameField = new UITheme.RoundedTextField();
        ageField = new UITheme.RoundedTextField();

        genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        UITheme.styleComboBox(genderCombo);

        trainNumberCombo = new JComboBox<>();
        UITheme.styleComboBox(trainNumberCombo);
        trainNumberCombo.addActionListener(e -> onTrainSelected());

        trainNameField = new UITheme.RoundedTextField();
        trainNameField.setEditable(false);

        classTypeCombo = new JComboBox<>(new String[]{"Sleeper", "AC 3 Tier", "AC 2 Tier", "General"});
        UITheme.styleComboBox(classTypeCombo);

        journeyDateField = new UITheme.RoundedTextField();
        journeyDateField.setText(LocalDate.now().plusDays(1).toString());

        sourceStationField = new UITheme.RoundedTextField();
        destinationStationField = new UITheme.RoundedTextField();

        form.add(createFieldGroup("Passenger Name *", passengerNameField));
        form.add(createFieldGroup("Age *", ageField));
        form.add(createFieldGroup("Gender *", genderCombo));
        form.add(createFieldGroup("Train Number *", trainNumberCombo));
        form.add(createFieldGroup("Train Name (Auto-filled)", trainNameField));
        form.add(createFieldGroup("Class Type *", classTypeCombo));
        form.add(createFieldGroup("Journey Date (YYYY-MM-DD) *", journeyDateField));
        form.add(createFieldGroup("Source Station *", sourceStationField));
        form.add(createFieldGroup("Destination Station *", destinationStationField));
        form.add(new JPanel() {{ setOpaque(false); }});

        card.add(form, BorderLayout.CENTER);

        // Action buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actions.setOpaque(false);

        UITheme.RoundedButton resetBtn = new UITheme.RoundedButton(
                "Reset Form", UITheme.MUTED_TEXT, new Color(71, 85, 105), 10
        );
        resetBtn.addActionListener(e -> resetForm());

        UITheme.RoundedButton bookBtn = new UITheme.RoundedButton(
                "Book Ticket", UITheme.TEAL, UITheme.TEAL_HOVER, 10
        );
        bookBtn.addActionListener(e -> handleBookTicket());

        actions.add(resetBtn);
        actions.add(bookBtn);
        card.add(actions, BorderLayout.SOUTH);

        wrapper.add(card);
        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JPanel createFieldGroup(String labelText, JComponent field) {
        JPanel group = new JPanel(new BorderLayout(0, 6));
        group.setOpaque(false);
        group.add(UITheme.createFieldLabel(labelText), BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);
        return group;
    }

    private void loadTrains() {
        trainNumberCombo.removeAllItems();
        trainNumberCombo.addItem("-- Select Train Number --");
        trainMap.clear();
        try {
            List<Train> trains = trainDAO.getAllTrains();
            for (Train t : trains) {
                trainMap.put(t.getTrainNumber(), t);
                trainNumberCombo.addItem(t.getTrainNumber());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load train list:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void onTrainSelected() {
        String selected = (String) trainNumberCombo.getSelectedItem();
        if (selected != null && trainMap.containsKey(selected)) {
            Train train = trainMap.get(selected);
            trainNameField.setText(train.getTrainName());
            sourceStationField.setText(train.getSourceStation());
            destinationStationField.setText(train.getDestinationStation());
        } else {
            trainNameField.setText("");
            sourceStationField.setText("");
            destinationStationField.setText("");
        }
    }

    private void handleBookTicket() {
        String name = passengerNameField.getText().trim();
        String ageText = ageField.getText().trim();
        String gender = (String) genderCombo.getSelectedItem();
        String trainNumber = (String) trainNumberCombo.getSelectedItem();
        String trainName = trainNameField.getText().trim();
        String classType = (String) classTypeCombo.getSelectedItem();
        String journeyDate = journeyDateField.getText().trim();
        String source = sourceStationField.getText().trim();
        String destination = destinationStationField.getText().trim();

        // Validate inputs
        String nameError = Validation.validatePassengerName(name);
        if (nameError != null) {
            showValidationError(nameError, passengerNameField);
            return;
        }

        String ageError = Validation.validateAge(ageText);
        if (ageError != null) {
            showValidationError(ageError, ageField);
            return;
        }

        if (trainNumber == null || !trainMap.containsKey(trainNumber)) {
            showValidationError("Please select a valid train number.", trainNumberCombo);
            return;
        }

        String dateError = Validation.validateJourneyDate(journeyDate);
        if (dateError != null) {
            showValidationError(dateError, journeyDateField);
            return;
        }

        if (Validation.isNullOrEmpty(source)) {
            showValidationError("Please enter the source station.", sourceStationField);
            return;
        }

        if (Validation.isNullOrEmpty(destination)) {
            showValidationError("Please enter the destination station.", destinationStationField);
            return;
        }

        if (source.equalsIgnoreCase(destination)) {
            showValidationError("Source and destination stations cannot be the same.", destinationStationField);
            return;
        }

        try {
            String pnr = PNRGenerator.generateUniquePNR(reservationDAO);
            Reservation reservation = new Reservation(
                    0,
                    pnr,
                    name,
                    Integer.parseInt(ageText),
                    gender,
                    trainNumber,
                    trainName,
                    classType,
                    journeyDate,
                    source,
                    destination
            );

            boolean saved = reservationDAO.createReservation(reservation);
            if (saved) {
                if (dashboardFrame != null) {
                    dashboardFrame.refreshDashboardData();
                }

                String summary = String.format(
                        "Ticket Booked Successfully!\n\n"
                        + "PNR Number: %s\n"
                        + "Status: CONFIRMED\n"
                        + "Passenger: %s (%d, %s)\n"
                        + "Train: %s - %s\n"
                        + "Class: %s\n"
                        + "Journey Date: %s\n"
                        + "Route: %s -> %s",
                        pnr, name, Integer.parseInt(ageText), gender,
                        trainNumber, trainName, classType, journeyDate, source, destination
                );

                JOptionPane.showMessageDialog(
                        this,
                        summary,
                        "Booking Confirmation - RailEase",
                        JOptionPane.INFORMATION_MESSAGE
                );
                resetForm();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Failed to save reservation. Please try again.",
                        "Booking Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Database error while booking ticket:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void showValidationError(String message, JComponent focusTarget) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
        focusTarget.requestFocus();
    }

    private void resetForm() {
        passengerNameField.setText("");
        ageField.setText("");
        genderCombo.setSelectedIndex(0);
        trainNumberCombo.setSelectedIndex(0);
        classTypeCombo.setSelectedIndex(0);
        journeyDateField.setText(LocalDate.now().plusDays(1).toString());
        trainNameField.setText("");
        sourceStationField.setText("");
        destinationStationField.setText("");
    }
}
