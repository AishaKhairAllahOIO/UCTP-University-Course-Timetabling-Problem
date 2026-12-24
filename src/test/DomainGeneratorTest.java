
package test;

import generator.DomainGenerator;
import model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DomainGeneratorTest {

    public static void main(String[] args) {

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

        Set<TimeSlot> availability =
                new HashSet<TimeSlot>();

        for (int period = 0; period < 6; period++) {

            availability.add(
                    new TimeSlot(DayOfWeek.SUNDAY, period)
            );

            availability.add(
                    new TimeSlot(DayOfWeek.MONDAY, period)
            );
        }

        Teacher theoryTeacher =
                new Teacher("Ahmad", availability);

        Teacher practicalTeacher =
                new Teacher("Mohammad", availability);

        Teacher fixedTeacher =
                new Teacher("Khaled", availability);

        List<Teacher> teachers =
                new ArrayList<Teacher>();

        teachers.add(theoryTeacher);
        teachers.add(practicalTeacher);
        teachers.add(fixedTeacher);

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

        List<Room> rooms = new ArrayList<Room>();
        rooms.add(lectureHall);
        rooms.add(lab);

        Course course = new Course(
                "Database Systems",
                "DB"
        );

        Curriculum curriculum = new Curriculum(cohort);

        List<Teacher> theoryTeachers =
                new ArrayList<Teacher>();

        theoryTeachers.add(theoryTeacher);

        List<Teacher> practicalTeachers =
                new ArrayList<Teacher>();

        practicalTeachers.add(practicalTeacher);

        CourseOffering offering = new CourseOffering(
                course,
                null,
                1,
                2,
                3,
                theoryTeachers,
                practicalTeachers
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
        activities.add(practicalActivity);

        FixedActivity fixedActivity = new FixedActivity(
                DayOfWeek.SUNDAY,
                2,
                2,
                fixedTeacher,
                lectureHall
        );

        List<FixedActivity> fixedActivities =
                new ArrayList<FixedActivity>();

        fixedActivities.add(fixedActivity);

        DomainGenerator generator =
                new DomainGenerator();

        Map<Activity, List<ActivityOption>> domains =
                generator.generateDomains(
                        activities,
                        teachers,
                        rooms,
                        fixedActivities
                );

        List<ActivityOption> theoryDomain =
                domains.get(theoryActivity);

        List<ActivityOption> practicalDomain =
                domains.get(practicalActivity);

        System.out.println("===== Theory Domain =====");

        for (ActivityOption option : theoryDomain) {
            System.out.println(option);
        }

        System.out.println("\n===== Practical Domain =====");

        for (ActivityOption option : practicalDomain) {
            System.out.println(option);
        }

        System.out.println("\n===== Test Results =====");

        System.out.println(
                "Theory domain size: " + theoryDomain.size()
        );

        System.out.println(
                "Practical domain size: " + practicalDomain.size()
        );

        boolean theoryRoomsCorrect = true;

        for (ActivityOption option : theoryDomain) {

            if (option.getRoom().getType()
                    != RoomType.LECTURE_HALL) {

                theoryRoomsCorrect = false;
            }
        }

        boolean practicalRoomsCorrect = true;

        for (ActivityOption option : practicalDomain) {

            if (option.getRoom().getType()
                    != RoomType.LAB) {

                practicalRoomsCorrect = false;
            }
        }

        boolean theoryTeachersCorrect = true;

        for (ActivityOption option : theoryDomain) {

            if (option.getTeacher() != theoryTeacher) {
                theoryTeachersCorrect = false;
            }
        }

        boolean practicalTeachersCorrect = true;

        for (ActivityOption option : practicalDomain) {

            if (option.getTeacher() != practicalTeacher) {
                practicalTeachersCorrect = false;
            }
        }

        boolean noFixedConflicts = true;

        for (ActivityOption option : theoryDomain) {

            int start = option.getStartPeriod();
            int end = start + theoryActivity.getDuration();

            if (option.getDay() == DayOfWeek.SUNDAY) {

                boolean overlaps =
                        start < fixedActivity.getEndPeriod()
                                && fixedActivity.getStartPeriod() < end;

                if (overlaps
                        && option.getRoom() == fixedActivity.getRoom()) {

                    noFixedConflicts = false;
                }
            }
        }

        boolean withinDailyLimits = true;

        for (ActivityOption option : theoryDomain) {

            if (option.getStartPeriod()
                    + theoryActivity.getDuration() > 9) {

                withinDailyLimits = false;
            }
        }

        for (ActivityOption option : practicalDomain) {

            if (option.getStartPeriod()
                    + practicalActivity.getDuration() > 9) {

                withinDailyLimits = false;
            }
        }

        boolean allResourcesAvailable = true;

        allResourcesAvailable =
                allResourcesAvailable
                        && verifyAvailability(theoryActivity, theoryDomain)
                        && verifyAvailability(practicalActivity, practicalDomain);

        System.out.println(
                "Theory room types correct: " + theoryRoomsCorrect
        );

        System.out.println(
                "Practical room types correct: " + practicalRoomsCorrect
        );

        System.out.println(
                "Theory teachers correct: " + theoryTeachersCorrect
        );

        System.out.println(
                "Practical teachers correct: " + practicalTeachersCorrect
        );

        System.out.println(
                "No fixed activity conflicts: " + noFixedConflicts
        );

        System.out.println(
                "Within daily limits: " + withinDailyLimits
        );

        System.out.println(
                "All resources available: " + allResourcesAvailable
        );

        boolean passed =
                theoryDomain.size() == 7
                        && practicalDomain.size() == 8
                        && theoryRoomsCorrect
                        && practicalRoomsCorrect
                        && theoryTeachersCorrect
                        && practicalTeachersCorrect
                        && noFixedConflicts
                        && withinDailyLimits
                        && allResourcesAvailable;

        System.out.println("\nTest passed: " + passed);

        if (!passed) {
            throw new AssertionError(
                    "DomainGenerator test failed!"
            );
        }
    }

    private static boolean verifyAvailability(
            Activity activity,
            List<ActivityOption> domain) {

        for (ActivityOption option : domain) {

            int end = option.getStartPeriod()
                    + activity.getDuration();

            for (int period = option.getStartPeriod();
                 period < end;
                 period++) {

                TimeSlot slot = new TimeSlot(
                        option.getDay(),
                        period
                );

                if (!option.getTeacher().isAvailable(slot)) {
                    return false;
                }

                if (!option.getRoom().isAvailable(slot)) {
                    return false;
                }
            }
        }

        return true;
    }
}
