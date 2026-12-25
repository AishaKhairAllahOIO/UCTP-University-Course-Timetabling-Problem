package test;

import model.*;
import constraint.ConstraintChecker;
import search.SearchState;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class ConstraintCheckerTest {

    private static ConstraintChecker checker;
    private static SearchState state;

    private static Cohort cohort;
    private static StudentGroup group1;
    private static StudentGroup group2;

    private static Teacher theoryTeacher;
    private static Teacher practicalTeacher1;
    private static Teacher practicalTeacher2;

    private static Room hall;
    private static Room lab1;
    private static Room lab2;

    private static CourseOffering offering;

    public static void main(String[] args) {

        setup();

        testTeacherConflict();
        testRoomConflict();
        testTheoryPracticalConflict();
        testSameGroupPracticalConflict();
        testDifferentGroupsCanOverlap();
        testAdjacentActivitiesAllowed();

        System.out.println();
        System.out.println("All ConstraintChecker tests passed!");
    }

    private static void setup() {

        checker = new ConstraintChecker();
        state = new SearchState();

        AcademicYear year = new AcademicYear(
                LocalDate.of(2026, 9, 1),
                LocalDate.of(2027, 6, 30)
        );

        cohort = new Cohort(
                year,
                AcademicLevel.FOURTH,
                Specialization.AI
        );

        group1 = new StudentGroup("G1");
        group2 = new StudentGroup("G2");

        cohort.addGroup(group1);
        cohort.addGroup(group2);

        Set<TimeSlot> availability = new HashSet<TimeSlot>();

        for (int period = 0; period < 9; period++) {
            availability.add(
                    new TimeSlot(DayOfWeek.SUNDAY, period)
            );
        }

        theoryTeacher = new Teacher(
                "Theory Teacher",
                availability
        );

        practicalTeacher1 = new Teacher(
                "Practical Teacher 1",
                availability
        );

        practicalTeacher2 = new Teacher(
                "Practical Teacher 2",
                availability
        );

        hall = new Room(
                "Lecture Hall",
                RoomType.LECTURE_HALL,
                availability
        );

        lab1 = new Room(
                "Lab 1",
                RoomType.LAB,
                availability
        );

        lab2 = new Room(
                "Lab 2",
                RoomType.LAB,
                availability
        );

        Course course = new Course(
                "Database Systems",
                "DB"
        );

        Curriculum curriculum = new Curriculum(cohort);

        offering = new CourseOffering(
                course,
                null,
                1,
                2,
                2,
                Arrays.asList(theoryTeacher),
                Arrays.asList(
                        practicalTeacher1,
                        practicalTeacher2
                )
        );

        curriculum.addCourseOffering(offering);
    }

    private static ScheduledActivity createScheduled(
            ActivityType type,
            StudentGroup group,
            int startPeriod,
            Teacher teacher,
            Room room
    ) {

        Activity activity = new Activity(
                offering,
                type,
                group
        );

        ActivityOption option = new ActivityOption(
                DayOfWeek.SUNDAY,
                startPeriod,
                teacher,
                room
        );

        return new ScheduledActivity(activity, option);
    }

    private static void testTeacherConflict() {

        state.clear();

        ScheduledActivity existing = createScheduled(
                ActivityType.PRACTICAL,
                group1,
                0,
                practicalTeacher1,
                lab1
        );

        ScheduledActivity candidate = createScheduled(
                ActivityType.PRACTICAL,
                group2,
                0,
                practicalTeacher1,
                lab2
        );

        state.assign(existing);

        printResult(
                "Test 1 - Same teacher conflict",
                !checker.isConsistent(candidate, state)
        );
    }

    private static void testRoomConflict() {

        state.clear();

        ScheduledActivity existing = createScheduled(
                ActivityType.PRACTICAL,
                group1,
                0,
                practicalTeacher1,
                lab1
        );

        ScheduledActivity candidate = createScheduled(
                ActivityType.PRACTICAL,
                group2,
                0,
                practicalTeacher2,
                lab1
        );

        state.assign(existing);

        printResult(
                "Test 2 - Same room conflict",
                !checker.isConsistent(candidate, state)
        );
    }

    private static void testTheoryPracticalConflict() {

        state.clear();

        ScheduledActivity existing = createScheduled(
                ActivityType.THEORY,
                null,
                0,
                theoryTeacher,
                hall
        );

        ScheduledActivity candidate = createScheduled(
                ActivityType.PRACTICAL,
                group1,
                1,
                practicalTeacher1,
                lab1
        );

        state.assign(existing);

        printResult(
                "Test 3 - Theory and practical conflict",
                !checker.isConsistent(candidate, state)
        );
    }

    private static void testSameGroupPracticalConflict() {

        state.clear();

        ScheduledActivity existing = createScheduled(
                ActivityType.PRACTICAL,
                group1,
                0,
                practicalTeacher1,
                lab1
        );

        ScheduledActivity candidate = createScheduled(
                ActivityType.PRACTICAL,
                group1,
                1,
                practicalTeacher2,
                lab2
        );

        state.assign(existing);

        printResult(
                "Test 4 - Same group practical conflict",
                !checker.isConsistent(candidate, state)
        );
    }

    private static void testDifferentGroupsCanOverlap() {

        state.clear();

        ScheduledActivity existing = createScheduled(
                ActivityType.PRACTICAL,
                group1,
                0,
                practicalTeacher1,
                lab1
        );

        ScheduledActivity candidate = createScheduled(
                ActivityType.PRACTICAL,
                group2,
                0,
                practicalTeacher2,
                lab2
        );

        state.assign(existing);

        printResult(
                "Test 5 - Different groups can overlap",
                checker.isConsistent(candidate, state)
        );
    }

    private static void testAdjacentActivitiesAllowed() {

        state.clear();

        ScheduledActivity existing = createScheduled(
                ActivityType.PRACTICAL,
                group1,
                0,
                practicalTeacher1,
                lab1
        );

        ScheduledActivity candidate = createScheduled(
                ActivityType.PRACTICAL,
                group2,
                2,
                practicalTeacher1,
                lab1
        );

        state.assign(existing);

        printResult(
                "Test 6 - Adjacent activities are allowed",
                checker.isConsistent(candidate, state)
        );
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