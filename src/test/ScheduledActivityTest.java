package test;

import model.*;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class ScheduledActivityTest {

    public static void main(String[] args) {

        AcademicYear year = new AcademicYear(
                java.time.LocalDate.of(2026, 9, 1),
                java.time.LocalDate.of(2027, 6, 30)
        );

        Cohort cohort = new Cohort(
                year,
                AcademicLevel.FOURTH,
                Specialization.AI
        );

        Curriculum curriculum = new Curriculum(cohort);


        Set<TimeSlot> availability = new HashSet<TimeSlot>();
        availability.add(new TimeSlot(DayOfWeek.SUNDAY, 0));

        Teacher teacher = new Teacher("Ahmad", availability);

        Room room = new Room(
                "Hall A",
                RoomType.LECTURE_HALL,
                availability
        );

        Course course = new Course("Database Systems", "DB");

        CourseOffering offering = new CourseOffering(
                course,
                null,
                1,
                2,
                3,
                Arrays.asList(teacher),
                Arrays.asList(new Teacher("Sara", availability))
        );

        curriculum.addCourseOffering(offering);

        Activity theory = new Activity(
                offering,
                ActivityType.THEORY,
                null
        );

        ActivityOption validOption = new ActivityOption(
                DayOfWeek.SUNDAY,
                2,
                teacher,
                room
        );

        ScheduledActivity scheduled = new ScheduledActivity(
                theory,
                validOption
        );

        System.out.println(scheduled);
        System.out.println("End period: " + scheduled.getEndPeriod());

        try {
            ActivityOption invalidOption = new ActivityOption(
                    DayOfWeek.SUNDAY,
                    8,
                    teacher,
                    room
            );

            new ScheduledActivity(theory, invalidOption);

            System.out.println("ERROR: Invalid schedule was accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("Daily boundary validation passed.");
        }
    }
}
