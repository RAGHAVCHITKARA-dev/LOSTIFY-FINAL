package lostify;
import java.sql.*;
public class DatabaseConnection {
    public static Connection open() throws SQLException {
        return DriverManager.getConnection(System.getenv().getOrDefault("LOSTIFY_DB_URL", "jdbc:mysql://localhost:3306/lostify"), System.getenv().getOrDefault("LOSTIFY_DB_USER", "root"), System.getenv().getOrDefault("LOSTIFY_DB_PASSWORD", ""));
    }
}
