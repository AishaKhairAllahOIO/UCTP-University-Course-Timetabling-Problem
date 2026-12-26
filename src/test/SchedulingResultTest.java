
package test;

import model.*;
import result.SchedulingResult;
import search.SearchStatistics;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SchedulingResultTest {

    public static void main(String[] args) {

        SearchStatistics statistics = new SearchStatistics();

        statistics.recordVisitedState(0);
        statistics.recordVisitedState(1);
        statistics.recordVisitedState(2);

        statistics.recordTestedOption();
        statistics.recordTestedOption();
        statistics.recordRejectedOption();

        statistics.recordBacktrack();

        AcademicYear year = new AcademicYear(
                LocalDate.of(2026, 9, 1),
                LocalDate.of(2027, 6, 30)
        );

        Cohort cohort = new Cohort(
                year,
                AcademicLevel.FOURTH,
                Specialization.AI
        );

        Schedule schedule = new Schedule(cohort);

        List<Schedule> schedules = new ArrayList<Schedule>();
        schedules.add(schedule);

        SchedulingResult result = new SchedulingResult(
                true,
                schedules,
                120,
                2048,
                statistics
        );

        // Test 1: Success
        printResult(
                "Test 1 - Successful result",
                result.isSuccess()
        );

        // Test 2: Schedule count
        printResult(
                "Test 2 - Schedule count",
                result.getSchedules().size() == 1
        );

        // Test 3: Execution time
        printResult(
                "Test 3 - Execution time",
                result.getExecutionTime() == 120
        );

        // Test 4: Memory usage
        printResult(
                "Test 4 - Memory usage",
                result.getMemoryUsed() == 2048
        );

        // Test 5: Visited states
        printResult(
                "Test 5 - Visited states",
                result.getVisitedStates() == 3
        );

        // Test 6: Tested options
        printResult(
                "Test 6 - Tested options",
                result.getTestedOptions() == 2
        );

        // Test 7: Rejected options
        printResult(
                "Test 7 - Rejected options",
                result.getRejectedOptions() == 1
        );

        // Test 8: Backtracks
        printResult(
                "Test 8 - Backtracks",
                result.getBacktracks() == 1
        );

        // Test 9: Maximum depth
        printResult(
                "Test 9 - Maximum depth",
                result.getMaximumDepth() == 2
        );

        // Test 10: Independent statistics snapshot
        statistics.recordVisitedState(5);

        printResult(
                "Test 10 - Statistics snapshot remains unchanged",
                result.getVisitedStates() == 3
                        && result.getMaximumDepth() == 2
        );

        // Test 11: External modification rejected
        boolean modificationRejected = false;

        try {
            result.getSchedules().clear();
        } catch (UnsupportedOperationException exception) {
            modificationRejected = true;
        }

        printResult(
                "Test 11 - External modification rejected",
                modificationRejected
        );

        // Test 12: Failed result
        SchedulingResult failedResult = new SchedulingResult(
                false,
                new ArrayList<Schedule>(),
                50,
                1024,
                new SearchStatistics()
        );

        printResult(
                "Test 12 - Failed result",
                !failedResult.isSuccess()
                        && failedResult.getSchedules().isEmpty()
        );

        System.out.println();
        System.out.println(result);

        System.out.println();
        System.out.println("All SchedulingResult tests passed!");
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
