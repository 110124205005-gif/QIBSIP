package dao;

import database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import models.Reservation;

/**
 * Data Access Object for creating, searching, counting, and cancelling reservations.
 */
public class ReservationDAO {

    /**
     * Checks whether a PNR number already exists in the database.
     */
    public boolean pnrExists(String pnrNumber) throws SQLException {
        String sql = "SELECT 1 FROM reservations WHERE pnr_number = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnrNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Inserts a new reservation into the database.
     *
     * @return true if inserted successfully
     */
    public boolean createReservation(Reservation reservation) throws SQLException {
        String sql = "INSERT INTO reservations ("
                   + "pnr_number, passenger_name, age, gender, train_number, train_name, "
                   + "class_type, journey_date, source_station, destination_station"
                   + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reservation.getPnrNumber());
            ps.setString(2, reservation.getPassengerName());
            ps.setInt(3, reservation.getAge());
            ps.setString(4, reservation.getGender());
            ps.setString(5, reservation.getTrainNumber());
            ps.setString(6, reservation.getTrainName());
            ps.setString(7, reservation.getClassType());
            ps.setString(8, reservation.getJourneyDate());
            ps.setString(9, reservation.getSourceStation());
            ps.setString(10, reservation.getDestinationStation());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Finds a reservation by its unique PNR number (case-insensitive).
     *
     * @return Reservation object or null if not found
     */
    public Reservation findByPNR(String pnrNumber) throws SQLException {
        String sql = "SELECT id, pnr_number, passenger_name, age, gender, train_number, train_name, "
                   + "class_type, journey_date, source_station, destination_station "
                   + "FROM reservations WHERE UPPER(pnr_number) = UPPER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnrNumber.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * Deletes a reservation by its PNR number.
     *
     * @return true if a record was deleted
     */
    public boolean cancelByPNR(String pnrNumber) throws SQLException {
        String sql = "DELETE FROM reservations WHERE UPPER(pnr_number) = UPPER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnrNumber.trim());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Returns total number of active reservations.
     */
    public int getTotalReservationsCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservations";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    /**
     * Returns the most recent reservations (for dashboard summary).
     */
    public List<Reservation> getRecentReservations(int limit) throws SQLException {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT id, pnr_number, passenger_name, age, gender, train_number, train_name, "
                   + "class_type, journey_date, source_station, destination_station "
                   + "FROM reservations ORDER BY id DESC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Reservation mapRow(ResultSet rs) throws SQLException {
        return new Reservation(
                rs.getInt("id"),
                rs.getString("pnr_number"),
                rs.getString("passenger_name"),
                rs.getInt("age"),
                rs.getString("gender"),
                rs.getString("train_number"),
                rs.getString("train_name"),
                rs.getString("class_type"),
                rs.getString("journey_date"),
                rs.getString("source_station"),
                rs.getString("destination_station")
        );
    }
}
