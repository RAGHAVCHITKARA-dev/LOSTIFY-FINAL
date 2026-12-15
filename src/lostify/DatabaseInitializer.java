package lostify;
import java.sql.*;
public class DatabaseInitializer {
    public static void initialize() throws SQLException {
        try (Connection c = DatabaseConnection.open(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS users (username VARCHAR(80) PRIMARY KEY, password VARCHAR(255) NOT NULL, role VARCHAR(15) NOT NULL)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS items (id VARCHAR(40) PRIMARY KEY, kind VARCHAR(10), name VARCHAR(150), category VARCHAR(100), colour VARCHAR(100), location VARCHAR(150), report_date VARCHAR(10), description VARCHAR(1000), owner VARCHAR(80) NOT NULL, status VARCHAR(20) NOT NULL, FOREIGN KEY(owner) REFERENCES users(username))");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS matches (lost_id VARCHAR(40), found_id VARCHAR(40), score INT, explanation VARCHAR(500), PRIMARY KEY(lost_id,found_id), FOREIGN KEY(lost_id) REFERENCES items(id), FOREIGN KEY(found_id) REFERENCES items(id))");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS claims (id VARCHAR(40) PRIMARY KEY, item_id VARCHAR(40) NOT NULL, claimant VARCHAR(80) NOT NULL, proof VARCHAR(1000) NOT NULL, status VARCHAR(20) NOT NULL, UNIQUE(item_id,claimant), FOREIGN KEY(item_id) REFERENCES items(id), FOREIGN KEY(claimant) REFERENCES users(username))");
        }
    }
}
