package dao;

import database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import models.Train;

/**
 * Data Access Object for querying sample trains.
 */
public class TrainDAO {

    /**
     * Returns all trains ordered by train number.
     */
    public List<Train> getAllTrains() throws SQLException {
        List<Train> trains = new ArrayList<>();
        String sql = "SELECT train_id, train_number, train_name, source_station, destination_station "
                   + "FROM trains ORDER BY train_number ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                trains.add(mapRow(rs));
            }
        }
        return trains;
    }

    /**
     * Finds a train by its train number.
     *
     * @return Train object or null if not found
     */
    public Train findByTrainNumber(String trainNumber) throws SQLException {
        String sql = "SELECT train_id, train_number, train_name, source_station, destination_station "
                   + "FROM trains WHERE train_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trainNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    private Train mapRow(ResultSet rs) throws SQLException {
        return new Train(
                rs.getInt("train_id"),
                rs.getString("train_number"),
                rs.getString("train_name"),
                rs.getString("source_station"),
                rs.getString("destination_station")
        );
    }
}
