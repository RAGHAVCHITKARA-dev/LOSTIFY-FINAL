package lostify;
import java.util.*;
public class ItemManager {
    private final ArrayList<ItemReport> reports=new ArrayList<>();
    public static String generateId(String prefix) { return prefix+UUID.randomUUID(); }
    public void add(ItemReport item) {
        if(findById(item.getId())!=null) throw new IllegalArgumentException("Duplicate item ID.");
        reports.add(item);
    }
    public ItemReport findById(String id) { for(ItemReport i:reports) if(i.getId().equalsIgnoreCase(id)) return i; return null; }
    public ItemReport[] getLostItems() { return filterByType("LOST"); }
    public ItemReport[] getFoundItems() { return filterByType("FOUND"); }
    private ItemReport[] filterByType(String type) { return reports.stream().filter(i->i.getReportType().equals(type)).toArray(ItemReport[]::new); }
    public ItemReport[] search(String keyword) {
        String key=keyword.toLowerCase(Locale.ROOT);
        return reports.stream().filter(i->(i.getName()+" "+i.getCategory()+" "+i.getColour()+" "+i.getLocation()+" "+i.getDate()+" "+i.getDescription()+" "+i.getStatus()).toLowerCase(Locale.ROOT).contains(key)).sorted(Comparator.comparing(ItemReport::getDate).reversed()).toArray(ItemReport[]::new);
    }
    public ItemReport[] getAll() { return reports.toArray(new ItemReport[0]); }
    public int size() { return reports.size(); }
    public void displayAll() { if(reports.isEmpty()) System.out.println("No reports available."); for(ItemReport i:reports) i.displayDetails(); }
    public void load(ItemReport item) { add(item); }
}
