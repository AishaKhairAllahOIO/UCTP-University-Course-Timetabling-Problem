
package result;

import model.Schedule;
import search.SearchStatistics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SchedulingResult {

    private final boolean success;
    private final List<Schedule> schedules;

    private final long executionTime;
    private final long memoryUsed;

    private final long visitedStates;
    private final long testedOptions;
    private final long rejectedOptions;
    private final long backtracks;
    private final int maximumDepth;

    public SchedulingResult(
            boolean success,
            List<Schedule> schedules,
            long executionTime,
            long memoryUsed,
            SearchStatistics statistics
    ) {

        if (schedules == null) {
            throw new IllegalArgumentException(
                    "Schedules cannot be null"
            );
        }

        if (schedules.contains(null)) {
            throw new IllegalArgumentException(
                    "Schedules cannot contain null"
            );
        }

        if (statistics == null) {
            throw new IllegalArgumentException(
                    "Search statistics cannot be null"
            );
        }

        if (executionTime < 0 || memoryUsed < 0) {
            throw new IllegalArgumentException(
                    "Performance metrics cannot be negative"
            );
        }

        if (!success && !schedules.isEmpty()) {
            throw new IllegalArgumentException(
                    "Failed result cannot contain schedules"
            );
        }

        if (success && schedules.isEmpty()) {
            throw new IllegalArgumentException(
                    "Successful result must contain schedules"
            );
        }

        this.success = success;
        this.schedules = new ArrayList<Schedule>(schedules);

        this.executionTime = executionTime;
        this.memoryUsed = memoryUsed;

        this.visitedStates = statistics.getVisitedStates();
        this.testedOptions = statistics.getTestedOptions();
        this.rejectedOptions = statistics.getRejectedOptions();
        this.backtracks = statistics.getBacktracks();
        this.maximumDepth = statistics.getMaximumDepth();
    }

    public boolean isSuccess() {
        return success;
    }

    public List<Schedule> getSchedules() {
        return Collections.unmodifiableList(schedules);
    }

    public long getExecutionTime() {
        return executionTime;
    }

    public long getMemoryUsed() {
        return memoryUsed;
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

        return "SchedulingResult {" +
                "success=" + success +
                ", schedules=" + schedules.size() +
                ", executionTime=" + executionTime +
                " ms, memoryUsed=" + memoryUsed +
                " bytes, visitedStates=" + visitedStates +
                ", testedOptions=" + testedOptions +
                ", rejectedOptions=" + rejectedOptions +
                ", backtracks=" + backtracks +
                ", maximumDepth=" + maximumDepth +
                '}';
    }
}
