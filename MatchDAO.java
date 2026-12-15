package lostify;
import java.sql.*;
public class MatchDAO {
    public void save(MatchResult[] matches) throws SQLException {
        try(Connection c=DatabaseConnection.open(); PreparedStatement p=c.prepareStatement("INSERT INTO matches VALUES (?,?,?,?) ON DUPLICATE KEY UPDATE score=VALUES(score), explanation=VALUES(explanation)"); PreparedStatement u=c.prepareStatement("UPDATE items SET status='MATCHED' WHERE id=? AND status='OPEN'")) {
            c.setAutoCommit(false);
            try {
                for(MatchResult m:matches) {
                    p.setString(1,m.getLostId()); p.setString(2,m.getFoundId()); p.setInt(3,m.getScore()); p.setString(4,m.getExplanation()); p.executeUpdate();
                    u.setString(1,m.getLostId()); u.executeUpdate(); u.setString(1,m.getFoundId()); u.executeUpdate();
                }
                c.commit();
            } catch(SQLException e) { c.rollback(); throw e; }
        }
    }
    public MatchHistoryManager load() throws SQLException {
        MatchHistoryManager h=new MatchHistoryManager();
        try(Connection c=DatabaseConnection.open(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT * FROM matches")) {
            while(r.next()) h.add(new MatchResult(r.getString(1),r.getString(2),r.getInt(3),r.getString(4)));
        }
        return h;
    }
}
