package result;

import model.Schedule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SchedulingResult {

    private final boolean success;
    private final List<Schedule> schedules;

    private final long executionTime;
    private final long visitedStates;
    private final long memoryUsed;

    public SchedulingResult(
            boolean success,
            List<Schedule> schedules,
            long executionTime,
            long visitedStates,
            long memoryUsed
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

        if (executionTime < 0
                || visitedStates < 0
                || memoryUsed < 0) {

            throw new IllegalArgumentException(
                    "Performance metrics cannot be negative"
            );
        }

        if (!success && !schedules.isEmpty()) {
            throw new IllegalArgumentException(
                    "Failed result cannot contain schedules"
            );
        }

        this.success = success;
        this.schedules = new ArrayList<Schedule>(schedules);

        this.executionTime = executionTime;
        this.visitedStates = visitedStates;
        this.memoryUsed = memoryUsed;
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

    public long getVisitedStates() {
        return visitedStates;
    }

    public long getMemoryUsed() {
        return memoryUsed;
    }

    @Override
    public String toString() {

        return "SchedulingResult {" +
                "success=" + success +
                ", schedules=" + schedules.size() +
                ", executionTime=" + executionTime +
                " ms, visitedStates=" + visitedStates +
                ", memoryUsed=" + memoryUsed +
                " bytes}";
    }
}