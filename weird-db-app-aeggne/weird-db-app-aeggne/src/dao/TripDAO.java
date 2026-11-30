package dao;

import config.DatabaseConfig;
import model.Trip;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TripDAO {

    public int insert(Trip trip) throws SQLException {
        String sql = """
                INSERT INTO trip
                    (traveler_id, title, destination, start_date, end_date, accommodation, num_of_pax)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, trip.getTravelerId());
            stmt.setString(2, trip.getTitle());
            stmt.setString(3, trip.getDestination());
            stmt.setDate(4, trip.getStartDate() != null ? Date.valueOf(trip.getStartDate()) : null);
            stmt.setDate(5, trip.getEndDate() != null ? Date.valueOf(trip.getEndDate()) : null);
            stmt.setString(6, trip.getAccommodation());
            stmt.setInt(7, trip.getNumOfPax());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Inserting trip failed, no rows affected.");
            }

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    trip.setTripId(generatedId);
                    return generatedId;
                }
            }
            throw new SQLException("Inserting trip failed, no ID obtained.");
        }
    }

    public int insertWithId(Trip trip) throws SQLException {
        String sql = """
                INSERT INTO trip
                    (trip_id, traveler_id, title, destination, start_date, end_date, accommodation, num_of_pax)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        int id = trip.getTripId();

        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.setInt(2, trip.getTravelerId());
            stmt.setString(3, trip.getTitle());
            stmt.setString(4, trip.getDestination());
            stmt.setDate(5, trip.getStartDate() != null ? Date.valueOf(trip.getStartDate()) : null);
            stmt.setDate(6, trip.getEndDate() != null ? Date.valueOf(trip.getEndDate()) : null);
            stmt.setString(7, trip.getAccommodation());
            stmt.setInt(8, trip.getNumOfPax());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Inserting trip failed, no rows affected.");
            }

            trip.setTripId(id);
            return id;
    }
}

    public Trip findById(int tripId) throws SQLException {
        String sql = "SELECT * FROM trip WHERE trip_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, tripId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Trip> findAll() throws SQLException {
        String sql = "SELECT * FROM trip ORDER BY start_date ASC, trip_id ASC";

        List<Trip> trips = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                trips.add(mapRow(rs));
            }
        }
        return trips;
    }

    public List<Trip> findByTravelerId(int travelerId) throws SQLException {
        String sql = "SELECT * FROM trip WHERE traveler_id = ? ORDER BY start_date ASC, trip_id ASC";

        List<Trip> trips = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, travelerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    trips.add(mapRow(rs));
                }
            }
        }
        return trips;
    }

    public boolean update(Trip trip) throws SQLException {
        String sql = """
                UPDATE trip
                SET traveler_id = ?, title = ?, destination = ?, start_date = ?,
                    end_date = ?, accommodation = ?, num_of_pax = ?
                WHERE trip_id = ?
                """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, trip.getTravelerId());
            stmt.setString(2, trip.getTitle());
            stmt.setString(3, trip.getDestination());
            stmt.setDate(4, trip.getStartDate() != null ? Date.valueOf(trip.getStartDate()) : null);
            stmt.setDate(5, trip.getEndDate() != null ? Date.valueOf(trip.getEndDate()) : null);
            stmt.setString(6, trip.getAccommodation());
            stmt.setInt(7, trip.getNumOfPax());
            stmt.setInt(8, trip.getTripId());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int tripId) throws SQLException {
        String sql = "DELETE FROM trip WHERE trip_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, tripId);
            return stmt.executeUpdate() > 0;
        }
    }

    private Trip mapRow(ResultSet rs) throws SQLException {
        Date start = rs.getDate("start_date");
        Date end = rs.getDate("end_date");

        Trip trip = new Trip();
        trip.setTripId(rs.getInt("trip_id"));
        trip.setTravelerId(rs.getInt("traveler_id"));
        trip.setTitle(rs.getString("title"));
        trip.setDestination(rs.getString("destination"));
        trip.setStartDate(start != null ? start.toLocalDate() : null);
        trip.setEndDate(end != null ? end.toLocalDate() : null);
        trip.setAccommodation(rs.getString("accommodation"));
        trip.setNumOfPax(rs.getInt("num_of_pax"));
        return trip;
    }
}
