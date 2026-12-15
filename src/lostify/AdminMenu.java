package lostify;
import java.nio.file.Path;
import java.sql.*;
public class AdminMenu {
    private final InputHandler input;
    private final ClaimDAO claims=new ClaimDAO();
    public AdminMenu(InputHandler input) { this.input=input; }
    public void run() {
        while(true) {
            System.out.println("\n=== ADMIN MENU ===\n1. View reports\n2. View pending claims\n3. Approve claim and confirm handover\n4. Reject claim\n5. Update item status\n6. Analytics\n7. Export CSV\n8. Logout");
            try {
                int choice=input.readInt("Choose: ",1,8);
                switch(choice) {
                    case 1: new ItemDAO().load().displayAll(); break;
                    case 2: for(Claim c:claims.list(null)) if(c.status().equals("PENDING")) c.display(true); break;
                    case 3: if(input.readText("Physical handover verified? (yes/no): ").equalsIgnoreCase("yes")) { claims.decide(input.readText("Claim ID: "),true); System.out.println("Approved and returned."); } break;
                    case 4: claims.decide(input.readText("Claim ID: "),false); System.out.println("Rejected."); break;
                    case 5: markLostReturned(input.readText("Lost report ID (owner confirmed recovery): ")); break;
                    case 6: new AnalyticsService().display(new ItemDAO().load()); break;
                    case 7: new ReportExporter().export(new ItemDAO().load(),Path.of("reports.csv")); System.out.println("Exported reports.csv"); break;
                    case 8: return;
                }
            } catch(java.util.NoSuchElementException e) { return; }
            catch(Exception e) { System.out.println("Error: "+e.getMessage()); }
        }
    }
    private void markLostReturned(String id) throws SQLException,ItemNotFoundException {
        try(Connection c=DatabaseConnection.open(); PreparedStatement p=c.prepareStatement("UPDATE items SET status='RETURNED' WHERE id=? AND kind='LOST' AND status<>'RETURNED'")) {
            p.setString(1,id); if(p.executeUpdate()!=1) throw new ItemNotFoundException("Open lost report not found."); System.out.println("Marked returned.");
        }
    }
}
