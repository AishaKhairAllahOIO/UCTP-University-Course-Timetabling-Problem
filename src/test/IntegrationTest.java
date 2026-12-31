
package test;

import constraint.ConstraintChecker;
import generator.ActivityGenerator;
import generator.DomainGenerator;
import model.*;
import problem.SchedulingProblem;
import result.SchedulingResult;
import search.BacktrackingSolver;
import search.SearchState;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class IntegrationTest {

    public static void main(String[] args) {

        testCompleteSchedulingPipeline();

        System.out.println(
                "\nAll Integration tests passed!"
        );
    }

    private static void testCompleteSchedulingPipeline() {

        // 1. Create academic data.
        AcademicYear academicYear = new AcademicYear(
                LocalDate.of(2026, 9, 1),
                LocalDate.of(2027, 6, 30)
        );

        Cohort cohort = new Cohort(
                academicYear,
                AcademicLevel.FOURTH,
                Specialization.AI
        );

        StudentGroup group1 = new StudentGroup("G1");
        StudentGroup group2 = new StudentGroup("G2");

        cohort.addGroup(group1);
        cohort.addGroup(group2);

        // 2. Create availability.
        Set<TimeSlot> availability = new HashSet<TimeSlot>();

        for (DayOfWeek day : DayOfWeek.values()) {
            for (int period = 0; period < 9; period++) {

                availability.add(
                        new TimeSlot(day, period)
                );
            }
        }

        // 3. Create teachers and rooms.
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

        List<Teacher> teachers = Arrays.asList(
                theoryTeacher,
                practicalTeacher
        );

        List<Room> rooms = Arrays.asList(
                lectureHall,
                lab
        );

        List<FixedActivity> fixedActivities =
                new ArrayList<FixedActivity>();

        // 4. Create course and curriculum.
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
        //second course
        Course aiCourse = new Course(
                "Artificial Intelligence",
                "AI"
        );

        CourseOffering aiOffering = new CourseOffering(
                aiCourse,
                null,
                1,
                2,
                2,
                Arrays.asList(theoryTeacher),
                Arrays.asList(practicalTeacher)
        );

        curriculum.addCourseOffering(aiOffering);
        List<Cohort> cohorts = Arrays.asList(cohort);

        // 5. Generate activities automatically.
        ActivityGenerator activityGenerator =
                new ActivityGenerator();

        List<Activity> activities =
                activityGenerator.generateActivities(cohorts);

        check(activities.size() == 6,
                "Expected one theory and two practical activities");

        check(countActivities(
                activities,
                ActivityType.THEORY
        ) == 2, "Expected one theory activity");

        check(countActivities(
                activities,
                ActivityType.PRACTICAL
        ) == 4, "Expected two practical activities");

        System.out.println(
                "Test 1 - Activity generation passed!"
        );

        // 6. Generate domains automatically.
        DomainGenerator domainGenerator =
                new DomainGenerator();

        Map<Activity, List<ActivityOption>> domains =
                domainGenerator.generateDomains(
                        activities,
                        teachers,
                        rooms,
                        fixedActivities
                );

        check(domains.size() == activities.size(),
                "Every activity should have a domain");

        for (Activity activity : activities) {

            check(domains.containsKey(activity),
                    "Missing domain for activity");

            check(!domains.get(activity).isEmpty(),
                    "Activity domain should not be empty");
        }

        System.out.println(
                "Test 2 - Domain generation passed!"
        );

        // 7. Build the scheduling problem.
        SchedulingProblem problem = new SchedulingProblem(
                cohorts,
                fixedActivities,
                teachers,
                rooms,
                activities,
                domains
        );

        // 8. Run the solver.
        BacktrackingSolver solver =
                new BacktrackingSolver(problem);

        SchedulingResult result = solver.solve();

        check(result.isSuccess(),
                "Solver should find a valid schedule");

        check(result.getSchedules().size() == 1,
                "Expected one schedule for the cohort");

        Schedule schedule = result.getSchedules().get(0);

        check(schedule.getActivities().size() == 6,
                "All three activities should be scheduled");

        System.out.println(
                "Test 3 - Backtracking solver passed!"
        );

        // 9. Verify the final assignments.
        verifyAssignments(schedule);

        System.out.println(
                "Test 4 - Final schedule validation passed!"
        );
        printSchedule(schedule);


        // 10. Print statistics.
        System.out.println("\nScheduling Statistics:");

        System.out.println(
                "Generated activities: " + activities.size()
        );

        System.out.println(
                "Generated domains: " + domains.size()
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

        System.out.println(
                "Maximum depth: " + result.getMaximumDepth()
        );

        System.out.println(
                "Execution time: " + result.getExecutionTime() + " ms"
        );

        System.out.println(
                "Memory used: " + result.getMemoryUsed() + " bytes"
        );
    }

    private static int countActivities(
            List<Activity> activities,
            ActivityType type
    ) {

        int count = 0;

        for (Activity activity : activities) {

            if (activity.getType() == type) {
                count++;
            }
        }

        return count;
    }

    private static void verifyAssignments(Schedule schedule) {

        SearchState state = new SearchState();

        ConstraintChecker checker = new ConstraintChecker();

        for (ScheduledActivity scheduled
                : schedule.getActivities()) {

            check(
                    scheduled.getStartPeriod()
                            + scheduled.getDuration() <= 9,
                    "Activity exceeds daily limit"
            );

            Activity activity = scheduled.getActivity();

            if (activity.getType() == ActivityType.THEORY) {

                check(
                        scheduled.getRoom().getType()
                                == RoomType.LECTURE_HALL,
                        "Theory activity must use a lecture hall"
                );

                check(
                        activity.getCourseOffering()
                                .getTheoryTeachers()
                                .contains(scheduled.getTeacher()),
                        "Theory teacher is not eligible"
                );

            } else {

                check(
                        scheduled.getRoom().getType()
                                == RoomType.LAB,
                        "Practical activity must use a lab"
                );

                check(
                        activity.getCourseOffering()
                                .getPracticalTeachers()
                                .contains(scheduled.getTeacher()),
                        "Practical teacher is not eligible"
                );
            }

            check(
                    checker.isConsistent(scheduled, state),
                    "Final schedule contains a constraint violation"
            );

            state.assign(scheduled);
        }

        check(state.size() == 6,
                "Expected exactly three assignments");
    }
    private static void printSchedule(Schedule schedule) {

        System.out.println("\nGenerated Schedule:");
        System.out.println("----------------------------------------");

        for (ScheduledActivity scheduled
                : schedule.getActivities()) {

            Activity activity = scheduled.getActivity();

            String groupName;

            if (activity.getGroup() == null) {
                groupName = "Whole cohort";
            } else {
                groupName = activity.getGroup().getName();
            }

            System.out.println(
                    "Course: " +
                            activity.getCourseOffering()
                                    .getCourse().getName()
            );

            System.out.println(
                    "Type: " + activity.getType()
            );

            System.out.println(
                    "Group: " + groupName
            );

            System.out.println(
                    "Day: " + scheduled.getDay()
            );

            System.out.println(
                    "Start period: " +
                            scheduled.getStartPeriod()
            );

            System.out.println(
                    "End period: " +
                            scheduled.getEndPeriod()
            );

            System.out.println(
                    "Teacher: " +
                            scheduled.getTeacher().getName()
            );

            System.out.println(
                    "Room: " +
                            scheduled.getRoom().getName()
            );

            System.out.println("----------------------------------------");
        }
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
