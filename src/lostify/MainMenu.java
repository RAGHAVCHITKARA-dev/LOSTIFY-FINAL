package lostify;
public class MainMenu {
    private final InputHandler input;
    private final User user;
    private final ItemDAO items=new ItemDAO();
    private final ClaimDAO claims=new ClaimDAO();
    public MainMenu(InputHandler input,User user) { this.input=input; this.user=user; }
    public void run() {
        while(true) {
            System.out.println("\n=== STUDENT MENU ===\n1. Report lost item\n2. Report found item\n3. View reports\n4. Search reports\n5. Find matches\n6. Match history\n7. Claim item\n8. My claims\n9. Logout");
            try {
                int choice=input.readInt("Choose: ",1,9);
                switch(choice) {
                    case 1: addItem(true); break;
                    case 2: addItem(false); break;
                    case 3: items.load().displayAll(); break;
                    case 4: ItemReport[] results=items.load().search(input.readText("Keyword: ")); if(results.length==0) System.out.println("No matching reports found."); for(ItemReport i:results) i.displayDetails(); break;
                    case 5: MatchingTask task=new MatchingTask(); Thread worker=new Thread(task); worker.start(); worker.join(); if(task.getFailure()!=null) throw task.getFailure(); new MatchDAO().load().displayAll(); break;
                    case 6: new MatchDAO().load().displayAll(); break;
                    case 7: claims.submit(input.readText("Found item ID: "),user.username(),input.readText("Private ownership proof: ")); System.out.println("Claim submitted."); break;
                    case 8: for(Claim c:claims.list(user.username())) c.display(false); break;
                    case 9: return;
                }
            } catch(java.util.NoSuchElementException e) { return; }
            catch(InterruptedException e) { Thread.currentThread().interrupt(); return; }
            catch(Exception e) { System.out.println("Error: "+e.getMessage()); }
        }
    }
    private void addItem(boolean lost) throws java.sql.SQLException {
        String name=input.readText("Item name: "), category=input.readText("Category: "), colour=input.readText("Colour: "), location=input.readText("Location: "), date=input.readText("Date (YYYY-MM-DD): "), description=input.readText("Public description (keep unique ownership details private): ");
        InputValidator.validateDate(date);
        String id=ItemManager.generateId(lost?"L":"F");
        ItemReport report=lost?new LostItem(id,name,category,colour,location,date,description):new FoundItem(id,name,category,colour,location,date,description);
        report.setOwner(user.username()); items.insert(report); System.out.println("Saved: "+id);
    }
}
