package lostify;
import java.util.*;
public class MatchingService {
    private final SimilarityCalculator calculator=new SimilarityCalculator();
    public MatchResult[] findMatches(ItemManager manager) {
        ArrayList<MatchResult> results=new ArrayList<>();
        // ponytail: simple pair scan; index by category if campus volume grows.
        for(ItemReport l:manager.getLostItems()) for(ItemReport f:manager.getFoundItems()) {
            if(l.getStatus()==ItemStatus.RETURNED || f.getStatus()==ItemStatus.RETURNED) continue;
            int score=calculator.calculate(l,f);
            if(score>=50) results.add(new MatchResult(l.getId(),f.getId(),score,calculator.explain(l,f)));
        }
        results.sort(Comparator.comparingInt(MatchResult::getScore).reversed());
        return results.toArray(new MatchResult[0]);
    }
}
