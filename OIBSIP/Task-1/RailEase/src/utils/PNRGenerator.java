package utils;

import dao.ReservationDAO;
import java.security.SecureRandom;
import java.sql.SQLException;

/**
 * Generates unique PNR numbers for RailEase reservations.
 * Format: RE followed by 8 digits (e.g., RE48291034).
 */
public class PNRGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Generates a unique PNR number verified against the SQLite database.
     */
    public static String generateUniquePNR(ReservationDAO reservationDAO) throws SQLException {
        for (int attempt = 0; attempt < 20; attempt++) {
            int number = 10000000 + RANDOM.nextInt(90000000);
            String candidate = "RE" + number;
            if (!reservationDAO.pnrExists(candidate)) {
                return candidate;
            }
        }
        throw new SQLException("Unable to generate a unique PNR number after multiple attempts.");
    }
}
