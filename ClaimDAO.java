package lostify;
import java.sql.*;
import java.util.*;
public class ClaimDAO {
    public void submit(String itemId,String claimant,String proof) throws SQLException, ItemNotFoundException {
        try(Connection c=DatabaseConnection.open()) {
            c.setAutoCommit(false);
            try(PreparedStatement q=c.prepareStatement("SELECT kind,owner,status FROM items WHERE id=? FOR UPDATE"); PreparedStatement p=c.prepareStatement("INSERT INTO claims VALUES (?,?,?,?, 'PENDING')")) {
                q.setString(1,itemId);
                try(ResultSet r=q.executeQuery()) {
                    if(!r.next()) throw new ItemNotFoundException("Item not found.");
                    if(!r.getString(1).equals("FOUND") || r.getString(2).equalsIgnoreCase(claimant) || r.getString(3).equals("RETURNED")) throw new IllegalArgumentException("Cannot claim this item.");
                }
                p.setString(1,UUID.randomUUID().toString()); p.setString(2,itemId); p.setString(3,claimant); p.setString(4,proof); p.executeUpdate(); c.commit();
            } catch(SQLException | ItemNotFoundException | RuntimeException e) { c.rollback(); throw e; }
        }
    }
    public ArrayList<Claim> list(String claimant) throws SQLException {
        ArrayList<Claim> claims=new ArrayList<>();
        String sql=claimant==null?"SELECT * FROM claims":"SELECT * FROM claims WHERE claimant=?";
        try(Connection c=DatabaseConnection.open(); PreparedStatement p=c.prepareStatement(sql)) {
            if(claimant!=null) p.setString(1,claimant);
            try(ResultSet r=p.executeQuery()) { while(r.next()) claims.add(new Claim(r.getString(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5))); }
        }
        return claims;
    }
    public void decide(String id,boolean approve) throws SQLException {
        try(Connection c=DatabaseConnection.open()) {
            c.setAutoCommit(false);
            try {
                String item;
                try(PreparedStatement p=c.prepareStatement("SELECT item_id FROM claims WHERE id=? AND status='PENDING'")) {
                    p.setString(1,id); try(ResultSet r=p.executeQuery()) { if(!r.next()) throw new IllegalArgumentException("Pending claim not found."); item=r.getString(1); }
                }
                try(PreparedStatement p=c.prepareStatement("SELECT status FROM items WHERE id=? FOR UPDATE")) {
                    p.setString(1,item); try(ResultSet r=p.executeQuery()) { if(!r.next() || r.getString(1).equals("RETURNED")) throw new IllegalArgumentException("Item already returned or missing."); }
                }
                try(PreparedStatement p=c.prepareStatement("UPDATE claims SET status=? WHERE id=? AND status='PENDING'")) {
                    p.setString(1,approve?"APPROVED":"REJECTED"); p.setString(2,id); if(p.executeUpdate()!=1) throw new IllegalArgumentException("Claim already decided.");
                }
                if(approve) {
                    try(PreparedStatement p=c.prepareStatement("UPDATE items SET status='RETURNED' WHERE id=?")) { p.setString(1,item); p.executeUpdate(); }
                    try(PreparedStatement p=c.prepareStatement("UPDATE claims SET status='REJECTED' WHERE item_id=? AND status='PENDING'")) { p.setString(1,item); p.executeUpdate(); }
                }
                c.commit();
            } catch(SQLException | RuntimeException e) { c.rollback(); throw e; }
        }
    }
}
