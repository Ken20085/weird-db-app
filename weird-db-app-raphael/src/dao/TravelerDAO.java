package dao;

import config.DatabaseConfig;
import model.Traveler;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TravelerDAO {

    public int insert(Traveler traveler) throws SQLException {
        String sql = """
                INSERT INTO traveler
                    (first_name, last_name, contact_number, email, emergency_contact_number)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, traveler.getFirstName());
            stmt.setString(2, traveler.getLastName());
            stmt.setString(3, traveler.getContactNumber());
            stmt.setString(4, traveler.getEmail());
            stmt.setString(5, traveler.getEmergencyContactNumber());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Inserting traveler failed, no rows affected.");
            }

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    traveler.setTravelerId(generatedId);
                    return generatedId;
                }
            }
            throw new SQLException("Inserting traveler failed, no ID obtained.");
        }
    }

    public Traveler findById(int travelerId) throws SQLException {
        String sql = "SELECT * FROM traveler WHERE traveler_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, travelerId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Traveler> findAll() throws SQLException {
        String sql = "SELECT * FROM traveler ORDER BY last_name ASC, first_name ASC, traveler_id ASC";

        List<Traveler> travelers = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                travelers.add(mapRow(rs));
            }
        }
        return travelers;
    }

    public List<Traveler> findBySharedTrips(int travelerId) throws SQLException {
        String sql = """
                SELECT DISTINCT traveler.*
                FROM traveler
                JOIN trip_has_traveler shared_trip
                    ON shared_trip.traveler_traveler_id = traveler.traveler_id
                JOIN trip_has_traveler current_traveler_trip
                    ON current_traveler_trip.trip_trip_id = shared_trip.trip_trip_id
                WHERE current_traveler_trip.traveler_traveler_id = ?
                ORDER BY traveler.last_name ASC, traveler.first_name ASC, traveler.traveler_id ASC
                """;

        List<Traveler> travelers = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, travelerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    travelers.add(mapRow(rs));
                }
            }
        }
        return travelers;
    }

    public boolean update(Traveler traveler) throws SQLException {
        String sql = """
                UPDATE traveler
                SET first_name = ?, last_name = ?, contact_number = ?,
                    email = ?, emergency_contact_number = ?
                WHERE traveler_id = ?
                """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, traveler.getFirstName());
            stmt.setString(2, traveler.getLastName());
            stmt.setString(3, traveler.getContactNumber());
            stmt.setString(4, traveler.getEmail());
            stmt.setString(5, traveler.getEmergencyContactNumber());
            stmt.setInt(6, traveler.getTravelerId());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int travelerId) throws SQLException {
        String sql = "DELETE FROM traveler WHERE traveler_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, travelerId);
            return stmt.executeUpdate() > 0;
        }
    }

    private Traveler mapRow(ResultSet rs) throws SQLException {
        Traveler traveler = new Traveler();
        traveler.setTravelerId(rs.getInt("traveler_id"));
        traveler.setFirstName(rs.getString("first_name"));
        traveler.setLastName(rs.getString("last_name"));
        traveler.setContactNumber(rs.getString("contact_number"));
        traveler.setEmail(rs.getString("email"));
        traveler.setEmergencyContactNumber(rs.getString("emergency_contact_number"));
        return traveler;
    }
}
