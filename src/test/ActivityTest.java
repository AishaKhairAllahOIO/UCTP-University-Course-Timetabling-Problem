package test;


import model.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class ActivityTest {

    public static void main(String[] args) {

        AcademicYear year = new AcademicYear(
                java.time.LocalDate.of(2026, 9, 1),
                java.time.LocalDate.of(2027, 6, 30)
        );

        Cohort aiCohort = new Cohort(
                year,
                AcademicLevel.FOURTH,
                Specialization.AI
        );

        Cohort softwareCohort = new Cohort(
                year,
                AcademicLevel.FOURTH,
                Specialization.SOFTWARE
        );

        StudentGroup g1 = new StudentGroup("G1");
        StudentGroup g2 = new StudentGroup("G2");

        StudentGroup softwareG1 = new StudentGroup("G1");

        aiCohort.addGroup(g1);
        aiCohort.addGroup(g2);
        softwareCohort.addGroup(softwareG1);

        Curriculum curriculum = new Curriculum(aiCohort);

        Set<TimeSlot> availability = new HashSet<TimeSlot>();
        availability.add(new TimeSlot(DayOfWeek.SUNDAY, 0));

        Teacher theoryTeacher = new Teacher("Ahmad", availability);
        Teacher practicalTeacher = new Teacher("Sara", availability);

        Course course = new Course("Database Systems", "DB");

        CourseOffering offering = new CourseOffering(
                course,
                null,
                1,
                2,
                3,
                Arrays.asList(theoryTeacher),
                Arrays.asList(practicalTeacher)
        );

        curriculum.addCourseOffering(offering);

        Activity theory = new Activity(
                offering,
                ActivityType.THEORY,
                null
        );

        Activity practicalG1 = new Activity(
                offering,
                ActivityType.PRACTICAL,
                g1
        );

        Activity practicalG2 = new Activity(
                offering,
                ActivityType.PRACTICAL,
                g2
        );

        System.out.println(theory);
        System.out.println(practicalG1);
        System.out.println(practicalG2);

        System.out.println("Theory duration: " + theory.getDuration());
        System.out.println("Practical duration: " + practicalG1.getDuration());

        try {
            new Activity(
                    offering,
                    ActivityType.PRACTICAL,
                    softwareG1
            );

            System.out.println("ERROR: Invalid group was accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("Cohort validation passed.");
        }
    }
}
