package test;

import model.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class CurriculumTest {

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

        Teacher theoryTeacher = new Teacher("Ahmad", availability);
        Teacher practicalTeacher = new Teacher("Sara", availability);

        Course database = new Course("Database Systems", "DB");
        Course operating = new Course("Operating Systems", "OS");

        CourseOffering offering1 = new CourseOffering(
                database, "Advanced", 1, 2, 3,
                Arrays.asList(theoryTeacher),
                Arrays.asList(practicalTeacher)
        );

        CourseOffering offering2 = new CourseOffering(
                database, "Basic", 2, 2, 2,
                Arrays.asList(theoryTeacher),
                Arrays.asList(practicalTeacher)
        );

        CourseOffering offering3 = new CourseOffering(
                operating, null, 1, 3, 2,
                Arrays.asList(theoryTeacher),
                Arrays.asList(practicalTeacher)
        );

        curriculum.addCourseOffering(offering1);
        curriculum.addCourseOffering(offering2);
        curriculum.addCourseOffering(offering3);

        System.out.println(curriculum);
        System.out.println("Offerings: "
                + curriculum.getCourseOfferings());

        System.out.println(
                "Offering 1 belongs to curriculum: "
                        + (offering1.getCurriculum() == curriculum)
        );

        // Duplicate sequence test
        try {
            CourseOffering duplicate = new CourseOffering(
                    database, null, 1, 2, 2,
                    Arrays.asList(theoryTeacher),
                    Arrays.asList(practicalTeacher)
            );

            curriculum.addCourseOffering(duplicate);

            System.out.println("ERROR: Duplicate was accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("Duplicate sequence validation passed.");
        }

        // Same offering cannot belong to another curriculum
        try {
            Cohort anotherCohort = new Cohort(
                    year,
                    AcademicLevel.FOURTH,
                    Specialization.SOFTWARE
            );

            Curriculum anotherCurriculum =
                    new Curriculum(anotherCohort);

            anotherCurriculum.addCourseOffering(offering1);

            System.out.println("ERROR: Offering was shared.");

        } catch (IllegalArgumentException e) {
            System.out.println("Single curriculum ownership validation passed.");
        }
    }
}
