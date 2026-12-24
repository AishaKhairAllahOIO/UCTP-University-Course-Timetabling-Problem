package test;
import model.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class CourseOfferingTest {

    public static void main(String[] args) {

        Set<TimeSlot> availability = new HashSet<TimeSlot>();

        availability.add(new TimeSlot(DayOfWeek.SUNDAY, 0));
        availability.add(new TimeSlot(DayOfWeek.MONDAY, 1));

        Teacher teacher1 = new Teacher("Ahmad", availability);
        Teacher teacher2 = new Teacher("Sara", availability);

        Course course = new Course("Database Systems", "DB");

        CourseOffering offering = new CourseOffering(
                course,
                "Advanced",
                1,
                2,
                3,
                Arrays.asList(teacher1),
                Arrays.asList(teacher2)
        );

        System.out.println(offering);
        System.out.println("Sequence: " + offering.getSequenceNumber());
        System.out.println("Theory duration: " + offering.getTheoryDuration());
        System.out.println("Practical duration: " + offering.getPracticalDuration());
        System.out.println("Theory teachers: " + offering.getTheoryTeachers());
        System.out.println("Practical teachers: " + offering.getPracticalTeachers());
        System.out.println("Curriculum: " + offering.getCurriculum());

        try {
            new CourseOffering(
                    course,
                    null,
                    2,
                    2,
                    3,
                    Arrays.asList(teacher1),
                    Arrays.asList(teacher1)
            );

            System.out.println("ERROR: Expected exception was not thrown.");

        } catch (IllegalArgumentException e) {
            System.out.println("Teacher separation validation passed.");
        }
    }
}