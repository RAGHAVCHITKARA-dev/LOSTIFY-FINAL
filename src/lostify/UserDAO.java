package lostify;
import java.sql.*;
public class UserDAO {
    public void insert(String name, String hash, Role role) throws SQLException {
        try(Connection c=DatabaseConnection.open(); PreparedStatement p=c.prepareStatement("INSERT INTO users VALUES (?,?,?)")) {
            p.setString(1,name); p.setString(2,hash); p.setString(3,role.name()); p.executeUpdate();
        }
    }
    public User login(String name,String password) throws SQLException {
        try(Connection c=DatabaseConnection.open(); PreparedStatement p=c.prepareStatement("SELECT * FROM users WHERE username=?")) {
            p.setString(1,name); try(ResultSet r=p.executeQuery()) {
                if(r.next() && PasswordUtil.verify(password,r.getString("password"))) return new User(r.getString("username"),Role.valueOf(r.getString("role")));
                return null;
            }
        }
    }
}
