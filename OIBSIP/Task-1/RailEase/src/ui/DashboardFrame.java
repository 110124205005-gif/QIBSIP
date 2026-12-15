package ui;

import dao.ReservationDAO;
import dao.TrainDAO;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import models.Reservation;
import models.User;

/**
 * Main Dashboard screen with sidebar navigation, summary cards, and recent bookings.
 */
public class DashboardFrame extends JFrame {

    private final User currentUser;
    private final ReservationDAO reservationDAO;
    private final TrainDAO trainDAO;

    private JLabel totalReservationsLabel;
    private JLabel totalTrainsLabel;
    private DefaultTableModel recentTableModel;

    public DashboardFrame(User currentUser) {
        this.currentUser = currentUser;
        this.reservationDAO = new ReservationDAO();
        this.trainDAO = new TrainDAO();

        setTitle("RailEase - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(960, 640));
        setSize(1080, 700);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.LIGHT_BG);

        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildMainContent(), BorderLayout.CENTER);

        setContentPane(root);
        refreshDashboardData();
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBackground(UITheme.NAVY_BLUE);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(22, 18, 22, 18));

        LogoPanel logo = new LogoPanel(true, false, 40);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(28));

        JLabel navHeader = new JLabel("NAVIGATION");
        navHeader.setFont(new Font("Segoe UI", Font.BOLD, 11));
        navHeader.setForeground(new Color(148, 163, 184));
        navHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(navHeader);
        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(createNavButton("Dashboard", true, this::refreshDashboardData));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(createNavButton("Book Ticket", false, this::openReservationScreen));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(createNavButton("View Reservations", false, this::openViewReservationScreen));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(createNavButton("Cancel Ticket", false, this::openCancelReservationScreen));

        sidebar.add(Box.createVerticalGlue());

        UITheme.RoundedButton logoutBtn = new UITheme.RoundedButton(
                "Logout", UITheme.DANGER_RED, UITheme.DANGER_RED_HOVER, 10
        );
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.addActionListener(e -> handleLogout());
        sidebar.add(logoutBtn);

        return sidebar;
    }

    private JButton createNavButton(String text, boolean active, Runnable action) {
        Color base = active ? UITheme.SIDEBAR_ACTIVE : UITheme.NAVY_BLUE;
        Color hover = active ? UITheme.ROYAL_BLUE_HOVER : UITheme.SIDEBAR_HOVER;
        UITheme.RoundedButton btn = new UITheme.RoundedButton(text, base, hover, 10);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private JPanel buildMainContent() {
        JPanel main = new JPanel(new BorderLayout(0, 20));
        main.setBackground(UITheme.LIGHT_BG);
        main.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Top Welcome Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel welcomeText = new JPanel();
        welcomeText.setOpaque(false);
        welcomeText.setLayout(new BoxLayout(welcomeText, BoxLayout.Y_AXIS));

        JLabel welcomeLabel = new JLabel("Welcome, " + currentUser.getUsername() + "!");
        welcomeLabel.setFont(UITheme.TITLE_FONT);
        welcomeLabel.setForeground(UITheme.NAVY_BLUE);

        JLabel subtitle = new JLabel("Your Journey, Made Easy. Manage bookings and train reservations.");
        subtitle.setFont(UITheme.SUBTITLE_FONT);
        subtitle.setForeground(UITheme.MUTED_TEXT);

        welcomeText.add(welcomeLabel);
        welcomeText.add(Box.createVerticalStrut(4));
        welcomeText.add(subtitle);

        UITheme.RoundedButton refreshBtn = new UITheme.RoundedButton(
                "Refresh", UITheme.TEAL, UITheme.TEAL_HOVER, 10
        );
        refreshBtn.addActionListener(e -> refreshDashboardData());

        headerPanel.add(welcomeText, BorderLayout.WEST);
        headerPanel.add(refreshBtn, BorderLayout.EAST);
        main.add(headerPanel, BorderLayout.NORTH);

        // Center area: Stats Cards + Quick Actions + Recent Table
        JPanel centerPanel = new JPanel(new BorderLayout(0, 20));
        centerPanel.setOpaque(false);

        // Top Row: 2 Stat Cards + Quick Action Card
        JPanel cardsGrid = new JPanel(new GridLayout(1, 3, 18, 0));
        cardsGrid.setOpaque(false);

        totalReservationsLabel = new JLabel("0");
        cardsGrid.add(createStatCard("Total Reservations", totalReservationsLabel, "Active bookings in SQLite", UITheme.ROYAL_BLUE));

        totalTrainsLabel = new JLabel("0");
        cardsGrid.add(createStatCard("Available Trains", totalTrainsLabel, "Routes ready for booking", UITheme.TEAL));

        cardsGrid.add(createQuickActionsCard());

        centerPanel.add(cardsGrid, BorderLayout.NORTH);
        centerPanel.add(createRecentBookingsCard(), BorderLayout.CENTER);

        main.add(centerPanel, BorderLayout.CENTER);
        return main;
    }

    private UITheme.RoundedPanel createStatCard(String title, JLabel valueLabel, String hint, Color accentColor) {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel(16, UITheme.WHITE);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UITheme.CARD_TITLE_FONT);
        titleLbl.setForeground(UITheme.DARK_NAVY_TEXT);

        valueLabel.setFont(UITheme.STAT_NUMBER_FONT);
        valueLabel.setForeground(accentColor);

        JLabel hintLbl = new JLabel(hint);
        hintLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hintLbl.setForeground(UITheme.MUTED_TEXT);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(hintLbl, BorderLayout.SOUTH);
        return card;
    }

    private UITheme.RoundedPanel createQuickActionsCard() {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel(16, UITheme.WHITE);
        card.setLayout(new GridLayout(3, 1, 0, 8));
        card.setBorder(new EmptyBorder(14, 18, 14, 18));

        UITheme.RoundedButton bookBtn = new UITheme.RoundedButton(
                "Book Ticket", UITheme.ROYAL_BLUE, UITheme.ROYAL_BLUE_HOVER, 10
        );
        bookBtn.addActionListener(e -> openReservationScreen());

        UITheme.RoundedButton viewBtn = new UITheme.RoundedButton(
                "View Reservations", UITheme.TEAL, UITheme.TEAL_HOVER, 10
        );
        viewBtn.addActionListener(e -> openViewReservationScreen());

        UITheme.RoundedButton cancelBtn = new UITheme.RoundedButton(
                "Cancel Ticket", UITheme.DANGER_RED, UITheme.DANGER_RED_HOVER, 10
        );
        cancelBtn.addActionListener(e -> openCancelReservationScreen());

        card.add(bookBtn);
        card.add(viewBtn);
        card.add(cancelBtn);
        return card;
    }

    private UITheme.RoundedPanel createRecentBookingsCard() {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel(16, UITheme.WHITE);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel tableTitle = new JLabel("Recent Reservations");
        tableTitle.setFont(UITheme.CARD_TITLE_FONT);
        tableTitle.setForeground(UITheme.NAVY_BLUE);
        card.add(tableTitle, BorderLayout.NORTH);

        String[] columns = {"PNR", "Passenger", "Train", "Class", "Journey Date", "Route"};
        recentTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(recentTableModel);
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(UITheme.LIGHT_BG);
        table.getTableHeader().setForeground(UITheme.NAVY_BLUE);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setGridColor(new Color(226, 232, 240));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    /**
     * Reloads reservation counts and recent bookings from SQLite.
     */
    public void refreshDashboardData() {
        try {
            int count = reservationDAO.getTotalReservationsCount();
            int trainCount = trainDAO.getAllTrains().size();
            totalReservationsLabel.setText(String.valueOf(count));
            totalTrainsLabel.setText(String.valueOf(trainCount));

            recentTableModel.setRowCount(0);
            List<Reservation> recent = reservationDAO.getRecentReservations(8);
            for (Reservation r : recent) {
                recentTableModel.addRow(new Object[]{
                        r.getPnrNumber(),
                        r.getPassengerName(),
                        r.getTrainNumber() + " - " + r.getTrainName(),
                        r.getClassType(),
                        r.getJourneyDate(),
                        r.getSourceStation() + " -> " + r.getDestinationStation()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error loading dashboard data:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void openReservationScreen() {
        new ReservationFrame(this).setVisible(true);
    }

    private void openViewReservationScreen() {
        new ViewReservationFrame(this).setVisible(true);
    }

    private void openCancelReservationScreen() {
        new CancelReservationFrame(this).setVisible(true);
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }
}
