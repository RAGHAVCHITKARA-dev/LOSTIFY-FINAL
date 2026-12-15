package lostify;
import java.util.*;
public class MatchHistoryManager {
    private final ArrayList<MatchResult> matches=new ArrayList<>();
    private final HashSet<String> keys=new HashSet<>();
    public void add(MatchResult result) { if(keys.add(result.getLostId()+"|"+result.getFoundId())) matches.add(result); }
    public MatchResult[] getAll() { return matches.toArray(new MatchResult[0]); }
    public void displayAll() { if(matches.isEmpty()) System.out.println("No match history available."); for(MatchResult m:matches) m.display(); }
    public void load(MatchResult result) { add(result); }
}
