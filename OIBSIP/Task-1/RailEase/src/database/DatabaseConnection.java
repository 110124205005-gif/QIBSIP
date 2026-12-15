package database;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages the SQLite database connection, schema creation, and initial seed data.
 */
public class DatabaseConnection {

    private static final String DB_FOLDER = "database";
    private static final String DB_PATH = DB_FOLDER + File.separator + "railease.db";
    private static final String DB_URL = "jdbc:sqlite:" + DB_PATH;

    private static boolean initialized = false;

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC Driver not found: " + e.getMessage());
        }
    }

    /**
     * Returns a new Connection to database/railease.db.
     * Automatically initializes tables and sample data on first call.
     */
    public static Connection getConnection() throws SQLException {
        File folder = new File(DB_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();
        }
        Connection conn = DriverManager.getConnection(DB_URL);
        if (!initialized) {
            synchronized (DatabaseConnection.class) {
                if (!initialized) {
                    initializeDatabase(conn);
                    initialized = true;
                }
            }
        }
        return conn;
    }

    /**
     * Explicitly initializes the database schema and seed data.
     */
    public static void initialize() throws SQLException {
        try (Connection conn = getConnection()) {
            // Connection trigger initializes schema and seed data
        }
    }

    private static void initializeDatabase(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            // 1. users table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL UNIQUE,
                    password TEXT NOT NULL
                );
            """);

            // 2. trains table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS trains (
                    train_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    train_number TEXT NOT NULL UNIQUE,
                    train_name TEXT NOT NULL,
                    source_station TEXT NOT NULL,
                    destination_station TEXT NOT NULL
                );
            """);

            // 3. reservations table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS reservations (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    pnr_number TEXT NOT NULL UNIQUE,
                    passenger_name TEXT NOT NULL,
                    age INTEGER NOT NULL,
                    gender TEXT NOT NULL,
                    train_number TEXT NOT NULL,
                    train_name TEXT NOT NULL,
                    class_type TEXT NOT NULL,
                    journey_date TEXT NOT NULL,
                    source_station TEXT NOT NULL,
                    destination_station TEXT NOT NULL
                );
            """);
        }

        seedUsers(conn);
        seedTrains(conn);
    }

    private static void seedUsers(Connection conn) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM users";
        try (PreparedStatement ps = conn.prepareStatement(countSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String insertSql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            ps.setString(1, "admin");
            ps.setString(2, "admin123");
            ps.addBatch();

            ps.setString(1, "demo");
            ps.setString(2, "railease123");
            ps.addBatch();

            ps.executeBatch();
        }
    }

    private static void seedTrains(Connection conn) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM trains";
        try (PreparedStatement ps = conn.prepareStatement(countSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String[][] sampleTrains = {
            {"12951", "Mumbai Rajdhani Express", "Mumbai Central", "New Delhi"},
            {"12301", "Howrah Rajdhani Express", "Howrah Junction", "New Delhi"},
            {"12002", "Bhopal Shatabdi Express", "New Delhi", "Bhopal Junction"},
            {"12627", "Karnataka Express", "Bengaluru City", "New Delhi"},
            {"12723", "Telangana Express", "Hyderabad Deccan", "New Delhi"},
            {"12839", "Chennai Mail", "Howrah Junction", "Chennai Central"},
            {"22691", "Bengaluru Rajdhani Express", "Bengaluru City", "Hazrat Nizamuddin"},
            {"12123", "Deccan Queen Express", "Mumbai CSMT", "Pune Junction"}
        };

        String insertSql = "INSERT INTO trains (train_number, train_name, source_station, destination_station) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            for (String[] t : sampleTrains) {
                ps.setString(1, t[0]);
                ps.setString(2, t[1]);
                ps.setString(3, t[2]);
                ps.setString(4, t[3]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
