
package test;

import search.SearchStatistics;

public class SearchStatisticsTest {

    public static void main(String[] args) {

        SearchStatistics statistics = new SearchStatistics();

        // Test 1: Initial values
        printResult(
                "Test 1 - Initially zero",
                statistics.getVisitedStates() == 0
                        && statistics.getTestedOptions() == 0
                        && statistics.getRejectedOptions() == 0
                        && statistics.getBacktracks() == 0
                        && statistics.getMaximumDepth() == 0
        );

        // Test 2: Record visited states
        statistics.recordVisitedState(0);
        statistics.recordVisitedState(1);
        statistics.recordVisitedState(2);

        printResult(
                "Test 2 - Visited states count",
                statistics.getVisitedStates() == 3
        );

        // Test 3: Maximum depth
        printResult(
                "Test 3 - Maximum depth",
                statistics.getMaximumDepth() == 2
        );

        // Test 4: Maximum depth should not decrease
        statistics.recordVisitedState(1);

        printResult(
                "Test 4 - Maximum depth remains unchanged",
                statistics.getMaximumDepth() == 2
        );

        // Test 5: Maximum depth increases
        statistics.recordVisitedState(4);

        printResult(
                "Test 5 - Maximum depth increases",
                statistics.getMaximumDepth() == 4
        );

        // Test 6: Tested options
        statistics.recordTestedOption();
        statistics.recordTestedOption();
        statistics.recordTestedOption();

        printResult(
                "Test 6 - Tested options count",
                statistics.getTestedOptions() == 3
        );

        // Test 7: Rejected options
        statistics.recordRejectedOption();
        statistics.recordRejectedOption();

        printResult(
                "Test 7 - Rejected options count",
                statistics.getRejectedOptions() == 2
        );

        // Test 8: Backtracks
        statistics.recordBacktrack();
        statistics.recordBacktrack();

        printResult(
                "Test 8 - Backtracks count",
                statistics.getBacktracks() == 2
        );

        // Test 9: Rejected options cannot exceed tested options
        printResult(
                "Test 9 - Rejected options do not exceed tested options",
                statistics.getRejectedOptions()
                        <= statistics.getTestedOptions()
        );

        // Test 10: Negative depth rejected
        boolean negativeDepthRejected = false;

        try {
            statistics.recordVisitedState(-1);
        } catch (IllegalArgumentException exception) {
            negativeDepthRejected = true;
        }

        printResult(
                "Test 10 - Negative depth rejected",
                negativeDepthRejected
        );

        System.out.println();
        System.out.println(statistics);

        System.out.println();
        System.out.println("All SearchStatistics tests passed!");
    }

    private static void printResult(
            String description,
            boolean passed
    ) {

        System.out.println(description + ": " + passed);

        if (!passed) {
            throw new AssertionError(description);
        }
    }
}
