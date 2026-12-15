package lostify;
public class MatchingTask implements Runnable {
    private Exception failure;
    public Exception getFailure() { return failure; }
    public void run() {
        try {
            MatchResult[] results=new MatchingService().findMatches(new ItemDAO().load());
            new MatchDAO().save(results);
            System.out.println("Background matching complete: "+results.length+" potential pairs.");
        } catch(Exception e) { failure=e; }
    }
}
