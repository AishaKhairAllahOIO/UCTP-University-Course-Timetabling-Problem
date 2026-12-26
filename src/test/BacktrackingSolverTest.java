
package test;

import model.*;
import problem.SchedulingProblem;
import result.SchedulingResult;
import search.BacktrackingSolver;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BacktrackingSolverTest {

    public static void main(String[] args) {

        testSuccessfulSchedulingWithBacktracking();
        testUnsolvableProblem();
        testEmptyDomain();

        System.out.println("\nAll BacktrackingSolver tests passed!");
    }

    private static void testSuccessfulSchedulingWithBacktracking() {

        SchedulingProblem problem = createProblem(
                true,
                true,
                false
        );

        BacktrackingSolver solver =
                new BacktrackingSolver(problem);

        SchedulingResult result = solver.solve();

        check(result.isSuccess(),
                "Solver should find a valid solution");

        check(result.getSchedules().size() == 1,
                "One cohort should produce one schedule");

        Schedule schedule = result.getSchedules().get(0);

        check(schedule.getActivities().size() == 2,
                "Both activities should be scheduled");

        check(result.getVisitedStates() == 4,
                "Expected four visited states");

        check(result.getTestedOptions() == 4,
                "Expected four tested options");

        check(result.getRejectedOptions() == 1,
                "Expected one rejected option");

        check(result.getBacktracks() == 1,
                "Expected one backtrack");

        System.out.println(
                "Test 1 - Successful scheduling with backtracking passed!"
        );

        System.out.println(
                "Visited states: " + result.getVisitedStates()
        );

        System.out.println(
                "Tested options: " + result.getTestedOptions()
        );

        System.out.println(
                "Rejected options: " + result.getRejectedOptions()
        );

        System.out.println(
                "Backtracks: " + result.getBacktracks()
        );
    }

    private static void testUnsolvableProblem() {

        SchedulingProblem problem = createProblem(
                false,
                true,
                false
        );

        BacktrackingSolver solver =
                new BacktrackingSolver(problem);

        SchedulingResult result = solver.solve();

        check(!result.isSuccess(),
                "Solver should fail when no valid assignment exists");

        check(result.getSchedules().isEmpty(),
                "Failed result should not contain schedules");

        check(result.getBacktracks() == 1,
                "Solver should backtrack from the assigned activity");

        System.out.println(
                "Test 2 - Unsolvable problem passed!"
        );

        System.out.println(
                "Visited states: " + result.getVisitedStates()
        );

        System.out.println(
                "Backtracks: " + result.getBacktracks()
        );
    }

    private static void testEmptyDomain() {

        SchedulingProblem problem = createProblem(
                false,
                false,
                true
        );

        BacktrackingSolver solver =
                new BacktrackingSolver(problem);

        SchedulingResult result = solver.solve();

        check(!result.isSuccess(),
                "Solver should fail when an activity has an empty domain");

        check(result.getSchedules().isEmpty(),
                "Failed result should have no schedules");

        check(result.getTestedOptions() == 0,
                "No options should be tested");

        check(result.getVisitedStates() == 1,
                "Only the initial state should be visited");

        check(result.getBacktracks() == 0,
                "No assignment should require backtracking");

        System.out.println(
                "Test 3 - Empty domain passed!"
        );
    }

    private static SchedulingProblem createProblem(
            boolean theoryHasSecondOption,
            boolean practicalHasOption,
            boolean emptyTheoryDomain
    ) {

        AcademicYear academicYear = new AcademicYear(
                LocalDate.of(2026, 9, 1),
                LocalDate.of(2027, 6, 30)
        );

        Cohort cohort = new Cohort(
                academicYear,
                AcademicLevel.FOURTH,
                Specialization.AI
        );

        StudentGroup group = new StudentGroup("G1");
        cohort.addGroup(group);

        Set<TimeSlot> availability = new HashSet<TimeSlot>();

        for (int period = 0; period < 9; period++) {

            availability.add(
                    new TimeSlot(DayOfWeek.SUNDAY, period)
            );

            availability.add(
                    new TimeSlot(DayOfWeek.MONDAY, period)
            );
        }

        Teacher theoryTeacher =
                new Teacher("Theory Teacher", availability);

        Teacher practicalTeacher =
                new Teacher("Practical Teacher", availability);

        Room lectureHall = new Room(
                "Hall A",
                RoomType.LECTURE_HALL,
                availability
        );

        Room lab = new Room(
                "Lab A",
                RoomType.LAB,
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
                Arrays.asList(theoryTeacher),
                Arrays.asList(practicalTeacher)
        );

        curriculum.addCourseOffering(offering);

        Activity theoryActivity = new Activity(
                offering,
                ActivityType.THEORY,
                null
        );

        Activity practicalActivity = new Activity(
                offering,
                ActivityType.PRACTICAL,
                group
        );

        List<Activity> activities =
                new ArrayList<Activity>();

        activities.add(theoryActivity);

        if (!emptyTheoryDomain) {
            activities.add(practicalActivity);
        }

        List<ActivityOption> theoryDomain =
                new ArrayList<ActivityOption>();

        if (!emptyTheoryDomain) {

            theoryDomain.add(
                    new ActivityOption(
                            DayOfWeek.SUNDAY,
                            0,
                            theoryTeacher,
                            lectureHall
                    )
            );

            if (theoryHasSecondOption) {

                theoryDomain.add(
                        new ActivityOption(
                                DayOfWeek.MONDAY,
                                0,
                                theoryTeacher,
                                lectureHall
                        )
                );
            }
        }

        List<ActivityOption> practicalDomain =
                new ArrayList<ActivityOption>();

        if (practicalHasOption) {

            practicalDomain.add(
                    new ActivityOption(
                            DayOfWeek.SUNDAY,
                            0,
                            practicalTeacher,
                            lab
                    )
            );
        }

        Map<Activity, List<ActivityOption>> domains =
                new HashMap<Activity, List<ActivityOption>>();

        domains.put(theoryActivity, theoryDomain);

        if (!emptyTheoryDomain) {
            domains.put(practicalActivity, practicalDomain);
        }

        return new SchedulingProblem(
                Arrays.asList(cohort),
                new ArrayList<FixedActivity>(),
                Arrays.asList(theoryTeacher, practicalTeacher),
                Arrays.asList(lectureHall, lab),
                activities,
                domains
        );
    }

    private static void check(
            boolean condition,
            String message
    ) {

        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
