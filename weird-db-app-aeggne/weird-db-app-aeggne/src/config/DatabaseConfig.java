package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    private static final String url = "jdbc:mysql://localhost:3306/trip_manager";
    private static final String user = "root";
    private static final String password = "p@ssword";//"TripApp123!";

//    Changed the password of ur schema to "TripApp123!" for the root user in the MySQL database.
//    Used this query to change the password:
//    ALTER USER 'root'@'localhost' IDENTIFIED BY 'TripApp123!';
//    FLUSH PRIVILEGES;

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
