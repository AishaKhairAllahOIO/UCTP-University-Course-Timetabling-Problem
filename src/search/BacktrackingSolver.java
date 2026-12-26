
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

        activities = problem.getActivities();

        long memoryBefore = getUsedMemory();
        long startTime = System.nanoTime();

        boolean success = backtrack(0);

        long endTime = System.nanoTime();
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

        for (ActivityOption option : domain) {

            statistics.recordTestedOption();

            ScheduledActivity candidate =
                    new ScheduledActivity(activity, option);

            if (!constraintChecker.isConsistent(
                    candidate,
                    state
            )) {

                statistics.recordRejectedOption();
                continue;
            }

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

        return false;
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
