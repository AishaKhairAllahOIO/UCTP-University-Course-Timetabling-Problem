
package search;

import constraint.ConstraintChecker;
import model.Activity;
import model.ActivityOption;
import model.Cohort;
import model.Schedule;
import model.ScheduledActivity;
import problem.SchedulingProblem;
import result.SchedulingResult;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BacktrackingSolver {

    private final SchedulingProblem problem;
    private final ConstraintChecker constraintChecker;

    private SearchState state;
    private SearchStatistics statistics;

    private List<Activity> activities;
    private long nextProgressTime;
    private long searchStartTime;
    private long[] deadEndsByDepth;
    private long[] localDeadEndsByDepth;
    private boolean firstDeadEndRecorded;

    public BacktrackingSolver(SchedulingProblem problem) {

        if (problem == null) {
            throw new IllegalArgumentException(
                    "Scheduling problem cannot be null"
            );
        }

        this.problem = problem;
        this.constraintChecker = new ConstraintChecker();
    }

    public SchedulingResult solve() {

        state = new SearchState();
        statistics = new SearchStatistics();

        activities = new ArrayList<>(problem.getActivities());

        activities.sort(
                java.util.Comparator.comparing(
                        a -> a.getType() != model.ActivityType.THEORY
                )
        );
        long memoryBefore = getUsedMemory();
        long startTime = System.nanoTime();
        searchStartTime = startTime;
        deadEndsByDepth = new long[activities.size()];
        localDeadEndsByDepth = new long[activities.size()];
        firstDeadEndRecorded = false;
        nextProgressTime = startTime + 1_000_000_000L;

        boolean success = backtrack(0);

        long endTime = System.nanoTime();
        reportDeadEndDistribution();
        long memoryAfter = getUsedMemory();

        long executionTime =
                (endTime - startTime) / 1_000_000;

        long memoryUsed =
                Math.max(0, memoryAfter - memoryBefore);

        List<Schedule> schedules =
                success ? buildSchedules() :
                        new ArrayList<Schedule>();

        return new SchedulingResult(
                success,
                schedules,
                executionTime,
                memoryUsed,
                statistics
        );
    }

    private boolean backtrack(int index) {

        statistics.recordVisitedState(state.size());

        // All activities have been assigned.
        if (index == activities.size()) {
            return true;
        }

        Activity activity = activities.get(index);

        List<ActivityOption> domain =
                problem.getDomain(activity);

        boolean hadConsistentOption = false;

        for (ActivityOption option : domain) {

            statistics.recordTestedOption();
            reportProgressIfDue();

            ScheduledActivity candidate =
                    new ScheduledActivity(activity, option);

            if (!constraintChecker.isConsistent(
                    candidate,
                    state
            )) {

                statistics.recordRejectedOption();
                continue;
            }

            hadConsistentOption = true;

            // In-place assignment.
            state.assign(candidate);

            // Explore the next activity.
            if (backtrack(index + 1)) {
                return true;
            }

            // Restore the previous state.
            state.unassign(activity);

            statistics.recordBacktrack();
        }

        // Every option has been exhausted without a complete solution.
        deadEndsByDepth[index]++;
        if (!hadConsistentOption) {
            localDeadEndsByDepth[index]++;
        }
        if (!firstDeadEndRecorded) {
            firstDeadEndRecorded = true;
            long elapsedMs = (System.nanoTime() - searchStartTime) / 1_000_000;
            System.out.println("FIRST_DEAD_END: elapsedMs=" + elapsedMs
                    + ", depth=" + index
                    + ", activity=" + activity
                    + ", domainSize=" + domain.size()
                    + ", local=" + !hadConsistentOption
                    + ", visited=" + statistics.getVisitedStates()
                    + ", tested=" + statistics.getTestedOptions()
                    + ", rejected=" + statistics.getRejectedOptions()
                    + ", backtracks=" + statistics.getBacktracks());
            System.out.flush();
        }
        return false;
    }

    private void reportDeadEndDistribution() {
        StringBuilder summary = new StringBuilder("DEAD_ENDS_BY_DEPTH: ");
        for (int i = 0; i < deadEndsByDepth.length; i++) {
            if (deadEndsByDepth[i] != 0) {
                summary.append(i).append("=")
                        .append(deadEndsByDepth[i]).append("(local=")
                        .append(localDeadEndsByDepth[i]).append(") ");
            }
        }
        System.out.println(summary.toString());
        System.out.flush();
    }

    private void reportProgressIfDue() {
        long now = System.nanoTime();
        if (now < nextProgressTime) return;
        System.out.println("Progress: Visited=" + statistics.getVisitedStates()
                + ", Tested=" + statistics.getTestedOptions()
                + ", Rejected=" + statistics.getRejectedOptions()
                + ", Backtracks=" + statistics.getBacktracks()
                + ", Current depth=" + state.size()
                + ", Max depth=" + statistics.getMaximumDepth());
        reportDeadEndDistribution();
        nextProgressTime = now + 1_000_000_000L;
    }

    private List<Schedule> buildSchedules() {

        Map<Cohort, Schedule> schedules =
                new LinkedHashMap<Cohort, Schedule>();

        // Create one schedule for every cohort.
        for (Cohort cohort : problem.getCohorts()) {

            schedules.put(
                    cohort,
                    new Schedule(cohort)
            );
        }

        // Distribute assigned activities among cohorts.
        for (ScheduledActivity scheduledActivity
                : state.getAssignments()) {

            Cohort cohort = scheduledActivity
                    .getActivity()
                    .getCourseOffering()
                    .getCurriculum()
                    .getCohort();

            Schedule schedule = schedules.get(cohort);

            if (schedule == null) {
                throw new IllegalStateException(
                        "Activity belongs to an unknown cohort"
                );
            }

            schedule.addActivity(scheduledActivity);
        }

        return new ArrayList<Schedule>(
                schedules.values()
        );
    }

    private long getUsedMemory() {

        Runtime runtime = Runtime.getRuntime();

        return runtime.totalMemory()
                - runtime.freeMemory();
    }
}
