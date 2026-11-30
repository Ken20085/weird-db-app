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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TripDAO {

    public int insert(Trip trip) throws SQLException {
        String sql = """
                INSERT INTO trip (title, destination, start_date, end_date, accommodation, num_of_pax)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                bindTrip(stmt, trip, 1);
                if (stmt.executeUpdate() == 0) {
                    throw new SQLException("Inserting trip failed, no rows affected.");
                }

                int tripId;
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Inserting trip failed, no ID obtained.");
                    }
                    tripId = keys.getInt(1);
                }

                insertTravelerLinks(conn, tripId, trip.getTravelerIds());
                conn.commit();
                trip.setTripId(tripId);
                return tripId;
            } catch (SQLException e) {
                rollback(conn, e);
                throw e;
            }
        }
    }

    public int insertWithId(Trip trip) throws SQLException {
        String sql = """
                INSERT INTO trip
                    (trip_id, title, destination, start_date, end_date, accommodation, num_of_pax)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, trip.getTripId());
                bindTrip(stmt, trip, 2);
                if (stmt.executeUpdate() == 0) {
                    throw new SQLException("Inserting trip failed, no rows affected.");
                }

                insertTravelerLinks(conn, trip.getTripId(), trip.getTravelerIds());
                conn.commit();
                return trip.getTripId();
            } catch (SQLException e) {
                rollback(conn, e);
                throw e;
            }
        }
    }

    public Trip findById(int tripId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     tripQuery() + " WHERE t.trip_id = ?")) {
            stmt.setInt(1, tripId);
            List<Trip> trips = readTrips(stmt);
            return trips.isEmpty() ? null : trips.get(0);
        }
    }

    public List<Trip> findAll() throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     tripQuery() + " ORDER BY t.start_date ASC, t.trip_id ASC")) {
            return readTrips(stmt);
        }
    }

    public List<Trip> findByTravelerId(int travelerId) throws SQLException {
        String sql = tripQuery() + """
                 WHERE EXISTS (
                     SELECT 1 FROM trip_has_traveler filter_link
                     WHERE filter_link.trip_trip_id = t.trip_id
                       AND filter_link.traveler_traveler_id = ?
                 )
                 ORDER BY t.start_date ASC, t.trip_id ASC
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, travelerId);
            return readTrips(stmt);
        }
    }

    public boolean update(Trip trip) throws SQLException {
        String updateSql = """
                UPDATE trip
                SET title = ?, destination = ?, start_date = ?, end_date = ?,
                    accommodation = ?, num_of_pax = ?
                WHERE trip_id = ?
                """;

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement findTrip = conn.prepareStatement(
                        "SELECT trip_id FROM trip WHERE trip_id = ? FOR UPDATE")) {
                    findTrip.setInt(1, trip.getTripId());
                    try (ResultSet result = findTrip.executeQuery()) {
                        if (!result.next()) {
                            conn.commit();
                            return false;
                        }
                    }
                }

                try (PreparedStatement stmt = conn.prepareStatement(updateSql)) {
                    bindTrip(stmt, trip, 1);
                    stmt.setInt(7, trip.getTripId());
                    stmt.executeUpdate();
                }

                try (PreparedStatement deleteLinks = conn.prepareStatement(
                        "DELETE FROM trip_has_traveler WHERE trip_trip_id = ?")) {
                    deleteLinks.setInt(1, trip.getTripId());
                    deleteLinks.executeUpdate();
                }
                insertTravelerLinks(conn, trip.getTripId(), trip.getTravelerIds());
                conn.commit();
                return true;
            } catch (SQLException e) {
                rollback(conn, e);
                throw e;
            }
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

    private String tripQuery() {
        return """
                SELECT t.trip_id, t.title, t.destination, t.start_date, t.end_date,
                       t.accommodation, t.num_of_pax, link.traveler_traveler_id
                FROM trip t
                LEFT JOIN trip_has_traveler link ON link.trip_trip_id = t.trip_id
                """;
    }

    private List<Trip> readTrips(PreparedStatement stmt) throws SQLException {
        Map<Integer, Trip> tripsById = new LinkedHashMap<>();
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                int tripId = rs.getInt("trip_id");
                Trip trip = tripsById.get(tripId);
                if (trip == null) {
                    trip = mapRow(rs);
                    tripsById.put(tripId, trip);
                }

                int travelerId = rs.getInt("traveler_traveler_id");
                if (!rs.wasNull() && trip.getTravelerIds() != null) {
                    trip.getTravelerIds().add(travelerId);
                }
            }
        }
        return new ArrayList<>(tripsById.values());
    }

    private void bindTrip(PreparedStatement stmt, Trip trip, int startIndex) throws SQLException {
        stmt.setString(startIndex, trip.getTitle());
        stmt.setString(startIndex + 1, trip.getDestination());
        stmt.setDate(startIndex + 2, trip.getStartDate() != null ? Date.valueOf(trip.getStartDate()) : null);
        stmt.setDate(startIndex + 3, trip.getEndDate() != null ? Date.valueOf(trip.getEndDate()) : null);
        stmt.setString(startIndex + 4, trip.getAccommodation());
        stmt.setInt(startIndex + 5, trip.getNumOfPax());
    }

    private void insertTravelerLinks(Connection conn, int tripId, List<Integer> travelerIds)
            throws SQLException {
        if (travelerIds == null || travelerIds.isEmpty()) {
            return;
        }
        String sql = """
                INSERT INTO trip_has_traveler (trip_trip_id, traveler_traveler_id)
                VALUES (?, ?)
                """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int travelerId : travelerIds) {
                stmt.setInt(1, tripId);
                stmt.setInt(2, travelerId);
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    private void rollback(Connection conn, SQLException originalException) {
        try {
            conn.rollback();
        } catch (SQLException rollbackException) {
            originalException.addSuppressed(rollbackException);
        }
    }

    private Trip mapRow(ResultSet rs) throws SQLException {
        Date start = rs.getDate("start_date");
        Date end = rs.getDate("end_date");

        Trip trip = new Trip();
        trip.setTripId(rs.getInt("trip_id"));
        trip.setTitle(rs.getString("title"));
        trip.setDestination(rs.getString("destination"));
        trip.setStartDate(start != null ? start.toLocalDate() : null);
        trip.setEndDate(end != null ? end.toLocalDate() : null);
        trip.setAccommodation(rs.getString("accommodation"));
        trip.setNumOfPax(rs.getInt("num_of_pax"));
        return trip;
    }
}
