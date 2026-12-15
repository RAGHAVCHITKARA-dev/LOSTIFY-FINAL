package lostify;
import java.sql.*;
public class ItemDAO {
    public void insert(ItemReport i) throws SQLException {
        try(Connection c=DatabaseConnection.open(); PreparedStatement p=c.prepareStatement("INSERT INTO items VALUES (?,?,?,?,?,?,?,?,?,?)")) {
            String[] fields={i.getId(),i.getReportType(),i.getName(),i.getCategory(),i.getColour(),i.getLocation(),i.getDate(),i.getDescription(),i.getOwner(),i.getStatus().name()};
            for(int n=0;n<fields.length;n++) p.setString(n+1,fields[n]);
            p.executeUpdate();
        }
    }
    public ItemManager load() throws SQLException {
        ItemManager items=new ItemManager();
        try(Connection c=DatabaseConnection.open(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT * FROM items")) {
            while(r.next()) {
                String id=r.getString("id"), name=r.getString("name"), cat=r.getString("category"), colour=r.getString("colour"), loc=r.getString("location"), date=r.getString("report_date"), desc=r.getString("description");
                ItemReport item=r.getString("kind").equals("LOST")?new LostItem(id,name,cat,colour,loc,date,desc):new FoundItem(id,name,cat,colour,loc,date,desc);
                item.setOwner(r.getString("owner")); item.setStatus(ItemStatus.valueOf(r.getString("status"))); items.add(item);
            }
        }
        return items;
    }
}
