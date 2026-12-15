package lostify;
import java.nio.file.*;
public class SmokeTest {
    public static void main(String[] args) throws Exception {
        ItemManager items=new ItemManager();
        ItemReport l=new LostItem("L1","Wallet","Accessories","Black","Library","2026-12-10","Leather wallet");
        ItemReport f=new FoundItem("F1","Wallet","Accessories","Black","Library","2026-12-11","Leather wallet");
        items.add(l); items.add(f);
        assert items.search("library").length==2;
        assert items.search("2026-12-11")[0]==f;
        MatchResult[] matches=new MatchingService().findMatches(items);
        assert matches.length==1 && matches[0].getScore()==100;
        MatchHistoryManager h=new MatchHistoryManager(); h.add(matches[0]); h.add(matches[0]); assert h.getAll().length==1;
        f.setStatus(ItemStatus.RETURNED); assert new MatchingService().findMatches(items).length==0;
        try { InputValidator.validateDate("2026-02-30"); throw new AssertionError(); } catch(IllegalArgumentException expected) {}
        try { items.add(l); throw new AssertionError(); } catch(IllegalArgumentException expected) {}
        String hash=PasswordUtil.hash("password123"); assert PasswordUtil.verify("password123",hash); assert !PasswordUtil.verify("wrong",hash); assert !hash.equals(PasswordUtil.hash("password123"));
        Path folder=Files.createTempDirectory("lostify-test");
        Path csv=folder.resolve("reports.csv"); new ReportExporter().export(items,csv); assert Files.readString(csv).contains("RETURNED"); assert ReportExporter.quote("a,b\"c").equals("\"a,b\"\"c\"");
        FileManager legacy=new FileManager(folder.toString()); legacy.saveItems(items); ItemManager loaded=new ItemManager(); legacy.loadItems(loaded); assert loaded.size()==2;
        legacy.saveMatches(h); MatchHistoryManager loadedHistory=new MatchHistoryManager(); legacy.loadMatches(loadedHistory); assert loadedHistory.getAll().length==1;
        try(var paths=Files.list(folder)) { for(Path p:paths.toList()) Files.delete(p); } Files.delete(folder);
        System.out.println("PASS: search, matching, duplicate handling, returned exclusion, date validation, password hashing, CSV, legacy file round-trip.");
    }
}
