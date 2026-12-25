package test;


import model.*;
import search.SearchState;

import java.util.*;

public class SearchStateTest {

    public static void main(String[] args) {

        // 1. Prepare academic data
        AcademicYear year = new AcademicYear(
                java.time.LocalDate.of(2026, 9, 1),
                java.time.LocalDate.of(2027, 6, 30)
        );

        Cohort cohort = new Cohort(
                year,
                AcademicLevel.FOURTH,
                Specialization.AI
        );

        StudentGroup group = new StudentGroup("G1");

        Set<TimeSlot> availability = new HashSet<TimeSlot>();
        availability.add(
                new TimeSlot(DayOfWeek.SUNDAY, 0)
        );
        availability.add(
                new TimeSlot(DayOfWeek.SUNDAY, 1)
        );
        availability.add(
                new TimeSlot(DayOfWeek.SUNDAY, 2)
        );

        Teacher theoryTeacher =
                new Teacher("Ahmad", availability);

        Teacher practicalTeacher =
                new Teacher("Mohammad", availability);

        Room hall = new Room(
                "Hall A",
                RoomType.LECTURE_HALL,
                availability
        );

        Course course = new Course(
                "Database Systems",
                "DB"
        );

        Curriculum curriculum = new Curriculum(cohort);

        CourseOffering offering = new CourseOffering(
                course,
                null,
                1,
                2,
                2,
                Collections.singletonList(theoryTeacher),
                Collections.singletonList(practicalTeacher)
        );

        curriculum.addCourseOffering(offering);

        // 2. Create an activity
        Activity activity = new Activity(
                offering,
                ActivityType.THEORY,
                null
        );

        ActivityOption option = new ActivityOption(
                DayOfWeek.SUNDAY,
                0,
                theoryTeacher,
                hall
        );

        ScheduledActivity scheduledActivity =
                new ScheduledActivity(activity, option);

        // 3. Create SearchState
        SearchState state = new SearchState();

        System.out.println("Test 1 - Initially empty: "
                + state.isEmpty());

        System.out.println("Test 2 - Initial size: "
                + state.size());

        // 4. Assign activity
        state.assign(scheduledActivity);

        System.out.println("Test 3 - Size after assignment: "
                + state.size());

        System.out.println("Test 4 - Activity assigned: "
                + state.isAssigned(activity));

        System.out.println("Test 5 - Retrieved same assignment: "
                + (state.getAssignment(activity) == scheduledActivity));

        // 5. Test duplicate assignment
        boolean duplicateRejected = false;

        try {
            state.assign(scheduledActivity);
        } catch (IllegalStateException e) {
            duplicateRejected = true;
        }

        System.out.println("Test 6 - Duplicate rejected: "
                + duplicateRejected);

        // 6. Test unassign
        ScheduledActivity removed =
                state.unassign(activity);

        System.out.println("Test 7 - Removed correct assignment: "
                + (removed == scheduledActivity));

        System.out.println("Test 8 - Activity unassigned: "
                + !state.isAssigned(activity));

        System.out.println("Test 9 - Size after unassign: "
                + state.size());

        // 7. Test removing a non-existing activity
        ScheduledActivity missing =
                state.unassign(activity);

        System.out.println("Test 10 - Missing assignment returns null: "
                + (missing == null));

        // 8. Test unmodifiable assignments
        state.assign(scheduledActivity);

        boolean modificationRejected = false;

        try {
            state.getAssignments().clear();
        } catch (UnsupportedOperationException e) {
            modificationRejected = true;
        }

        System.out.println("Test 11 - External modification rejected: "
                + modificationRejected);

        // 9. Test clear
        state.clear();

        System.out.println("Test 12 - Empty after clear: "
                + state.isEmpty());

        System.out.println("Test 13 - Final size: "
                + state.size());
    }
}
