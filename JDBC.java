import java.sql.*;

public class JDBC {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/cruise_booking";
        String user = "root";
        String password = System.getenv("DB_PASSWORD");

        String sql = """
        SELECT *
        FROM `user`
        """;

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                int userId = rs.getInt("user_id");
                int tripId = rs.getInt("trip_id");
                String firstName = rs.getString("first_name");
                String lastName = rs.getString("last_name");
                String contactNumber = rs.getString("contact_number");
                String email = rs.getString("email");
                String emergencyContact = rs.getString("emergency_contact_number");
                String bookedPlan = rs.getString("booked_plan");

                System.out.printf(
                        "#%d | Trip %d | %s %s | %s | %s | EC: %s | Plan: %s%n",
                        userId, tripId, firstName, lastName,
                        contactNumber, email, emergencyContact, bookedPlan
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
