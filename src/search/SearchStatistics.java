
package search;

public class SearchStatistics {

    private long visitedStates;
    private long testedOptions;
    private long rejectedOptions;
    private long backtracks;
    private int maximumDepth;

    public SearchStatistics() {
        this.visitedStates = 0;
        this.testedOptions = 0;
        this.rejectedOptions = 0;
        this.backtracks = 0;
        this.maximumDepth = 0;
    }

    public void recordVisitedState(int depth) {

        if (depth < 0) {
            throw new IllegalArgumentException(
                    "Depth cannot be negative"
            );
        }

        visitedStates++;

        if (depth > maximumDepth) {
            maximumDepth = depth;
        }
    }

    public void recordTestedOption() {
        testedOptions++;
    }

    public void recordRejectedOption() {
        rejectedOptions++;
    }

    public void recordBacktrack() {
        backtracks++;
    }

    public long getVisitedStates() {
        return visitedStates;
    }

    public long getTestedOptions() {
        return testedOptions;
    }

    public long getRejectedOptions() {
        return rejectedOptions;
    }

    public long getBacktracks() {
        return backtracks;
    }

    public int getMaximumDepth() {
        return maximumDepth;
    }

    @Override
    public String toString() {

        return "SearchStatistics {" +
                "visitedStates=" + visitedStates +
                ", testedOptions=" + testedOptions +
                ", rejectedOptions=" + rejectedOptions +
                ", backtracks=" + backtracks +
                ", maximumDepth=" + maximumDepth +
                '}';
    }
}
