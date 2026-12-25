package constraint;

import model.Activity;
import model.ActivityType;
import model.Cohort;
import model.ScheduledActivity;
import model.StudentGroup;
import search.SearchState;

public class ConstraintChecker {

    /**
     * Checks whether a candidate assignment is compatible
     * with all assignments currently stored in SearchState.
     */
    public boolean isConsistent(
            ScheduledActivity candidate,
            SearchState state
    ) {

        if (candidate == null) {
            throw new IllegalArgumentException(
                    "Candidate cannot be null"
            );
        }

        if (state == null) {
            throw new IllegalArgumentException(
                    "Search state cannot be null"
            );
        }

        Activity candidateActivity = candidate.getActivity();

        // An activity must not be assigned more than once.
        if (state.isAssigned(candidateActivity)) {
            return false;
        }

        for (ScheduledActivity existing : state.getAssignments()) {

            if (hasResourceConflict(candidate, existing)) {
                return false;
            }

            if (hasStudentConflict(candidate, existing)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Checks teacher and room conflicts.
     * These resources are shared across all cohorts.
     */
    private boolean hasResourceConflict(
            ScheduledActivity first,
            ScheduledActivity second
    ) {

        if (!overlaps(first, second)) {
            return false;
        }

        // A teacher cannot teach two overlapping activities.
        if (first.getTeacher().equals(second.getTeacher())) {
            return true;
        }

        // A room cannot host two overlapping activities.
        if (first.getRoom().equals(second.getRoom())) {
            return true;
        }

        return false;
    }

    /**
     * Checks conflicts between activities belonging
     * to the same cohort.
     */
    private boolean hasStudentConflict(
            ScheduledActivity first,
            ScheduledActivity second
    ) {

        if (!overlaps(first, second)) {
            return false;
        }

        Activity firstActivity = first.getActivity();
        Activity secondActivity = second.getActivity();

        Cohort firstCohort = getCohort(firstActivity);
        Cohort secondCohort = getCohort(secondActivity);

        // Different cohorts do not share students.
        if (!firstCohort.equals(secondCohort)) {
            return false;
        }

        ActivityType firstType = firstActivity.getType();
        ActivityType secondType = secondActivity.getType();

        // Theory is for the entire cohort.
        // Therefore, it cannot overlap with any activity
        // belonging to the same cohort.
        if (firstType == ActivityType.THEORY
                || secondType == ActivityType.THEORY) {
            return true;
        }

        // Both activities are practical.
        // They cannot overlap if they belong to the same group.
        StudentGroup firstGroup = firstActivity.getGroup();
        StudentGroup secondGroup = secondActivity.getGroup();

        return firstGroup.equals(secondGroup);
    }

    /**
     * Checks whether two activities overlap in time.
     */
    private boolean overlaps(
            ScheduledActivity first,
            ScheduledActivity second
    ) {

        if (!first.getDay().equals(second.getDay())) {
            return false;
        }

        return first.getStartPeriod() < second.getEndPeriod()
                && second.getStartPeriod() < first.getEndPeriod();
    }

    /**
     * Retrieves the cohort through the activity's relationships.
     */
    private Cohort getCohort(Activity activity) {

        return activity.getCourseOffering()
                .getCurriculum()
                .getCohort();
    }
}
