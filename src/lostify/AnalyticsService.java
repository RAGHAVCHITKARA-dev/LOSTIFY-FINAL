package lostify;
import java.util.*;
public class AnalyticsService {
    public void display(ItemManager manager) {
        ItemReport[] reports=manager.getAll();
        long lost=Arrays.stream(reports).filter(i->i.getReportType().equals("LOST")).count();
        long recovered=Arrays.stream(reports).filter(i->i.getReportType().equals("LOST") && i.getStatus()==ItemStatus.RETURNED).count();
        HashMap<String,Integer> categories=new HashMap<>();
        for(ItemReport i:reports) if(i.getReportType().equals("LOST")) categories.merge(i.getCategory().toLowerCase(Locale.ROOT),1,Integer::sum);
        System.out.println("Total: "+reports.length+" | Lost: "+lost+" | Found: "+(reports.length-lost));
        System.out.println("Recovered lost reports: "+recovered);
        System.out.printf("Recovery rate: %.2f%%%n",lost==0?0:100.0*recovered/lost);
        System.out.println("Lost categories: "+categories);
    }
}
