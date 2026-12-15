package lostify;
import java.sql.*;
public class AuthService {
    private final UserDAO users=new UserDAO();
    public void register(String name,String password,Role role) throws SQLException {
        if(!name.matches("[a-zA-Z0-9_]{3,40}")) throw new IllegalArgumentException("Username: 3-40 letters, digits or underscores.");
        if(password.length()<8) throw new IllegalArgumentException("Password must have at least 8 characters.");
        users.insert(name,PasswordUtil.hash(password),role);
    }
    public User login(String name,String password) throws SQLException {
        User user=users.login(name,password);
        if(user==null) throw new IllegalArgumentException("Invalid username or password.");
        return user;
    }
}
