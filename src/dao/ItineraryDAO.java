package dao;

import config.*;
import model.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ItineraryDAO {
    public int insert(ItineraryItem item) throws SQLException {
        String sql = """
                INSERT INTO itinerary
                    (trip_id, day, start_time, end_time, activity_name, activity_type, location, cost, description)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, item.getTripId());
            stmt.setInt(2, item.getDay());
            stmt.setTime(3, item.getStartTime() != null ? Time.valueOf(item.getStartTime()) : null);
            stmt.setTime(4, item.getEndTime() != null ? Time.valueOf(item.getEndTime()) : null);
            stmt.setString(5, item.getActivityName());
            stmt.setString(6, item.getActivityType());
            stmt.setString(7, item.getLocation());
            stmt.setBigDecimal(8, item.getCost());
            stmt.setString(9, item.getDescription());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Inserting itinerary item failed, no rows affected.");
            }

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    item.setItineraryId(generatedId);
                    return generatedId;
                }
            }
            throw new SQLException("Inserting itinerary item failed, no ID obtained.");
        }
    }

    public ItineraryItem findById(int itineraryId) throws SQLException {
        String sql = "SELECT * FROM itinerary WHERE itinerary_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, itineraryId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<ItineraryItem> findByTripId(int tripId) throws SQLException {
        String sql = """
                SELECT * FROM itinerary
                WHERE trip_id = ?
                ORDER BY day ASC, start_time ASC, itinerary_id ASC
                """;

        List<ItineraryItem> items = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, tripId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
        }
        return items;
    }

    public boolean update(ItineraryItem item) throws SQLException {
        String sql = """
                UPDATE itinerary
                SET trip_id = ?, day = ?, start_time = ?, end_time = ?,
                    activity_name = ?, activity_type = ?, location = ?, cost = ?, description = ?
                WHERE itinerary_id = ?
                """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, item.getTripId());
            stmt.setInt(2, item.getDay());
            stmt.setTime(3, item.getStartTime() != null ? Time.valueOf(item.getStartTime()) : null);
            stmt.setTime(4, item.getEndTime() != null ? Time.valueOf(item.getEndTime()) : null);
            stmt.setString(5, item.getActivityName());
            stmt.setString(6, item.getActivityType());
            stmt.setString(7, item.getLocation());
            stmt.setBigDecimal(8, item.getCost());
            stmt.setString(9, item.getDescription());
            stmt.setInt(10, item.getItineraryId());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int itineraryId) throws SQLException {
        String sql = "DELETE FROM itinerary WHERE itinerary_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, itineraryId);
            return stmt.executeUpdate() > 0;
        }
    }

    private ItineraryItem mapRow(ResultSet rs) throws SQLException {
        Time start = rs.getTime("start_time");
        Time end = rs.getTime("end_time");

        ItineraryItem item = new ItineraryItem();
        item.setItineraryId(rs.getInt("itinerary_id"));
        item.setTripId(rs.getInt("trip_id"));
        item.setDay(rs.getInt("day"));
        item.setStartTime(start != null ? start.toLocalTime() : null);
        item.setEndTime(end != null ? end.toLocalTime() : null);
        item.setActivityName(rs.getString("activity_name"));
        item.setActivityType(rs.getString("activity_type"));
        item.setLocation(rs.getString("location"));
        item.setCost(rs.getBigDecimal("cost"));
        item.setDescription(rs.getString("description"));
        return item;
    }
}
