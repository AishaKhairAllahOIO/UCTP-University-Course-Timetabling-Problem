
package test;

import generator.ActivityGenerator;
import model.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ActivityGeneratorTest {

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

        StudentGroup group1 = new StudentGroup("G1");
        StudentGroup group2 = new StudentGroup("G2");

        cohort.addGroup(group1);
        cohort.addGroup(group2);

        Set<TimeSlot> availability = new HashSet<TimeSlot>();

        availability.add(
                new TimeSlot(DayOfWeek.SUNDAY, 0)
        );

        Teacher theoryTeacher = new Teacher(
                "Ahmad",
                availability
        );

        Teacher practicalTeacher = new Teacher(
                "Mohammad",
                availability
        );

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

        List<Cohort> cohorts = new ArrayList<Cohort>();
        cohorts.add(cohort);

        ActivityGenerator generator = new ActivityGenerator();

        List<Activity> activities =
                generator.generateActivities(cohorts);

        System.out.println("===== Generated Activities =====");

        for (Activity activity : activities) {
            System.out.println(activity);
        }

        int theoryCount = 0;
        int practicalCount = 0;

        boolean theoryHasNoGroup = false;
        boolean practicalGroupsCorrect = false;

        for (Activity activity : activities) {

            if (activity.getType() == ActivityType.THEORY) {

                theoryCount++;

                if (activity.getGroup() == null) {
                    theoryHasNoGroup = true;
                }
            }

            if (activity.getType() == ActivityType.PRACTICAL) {

                practicalCount++;

                if (activity.getGroup() == group1
                        || activity.getGroup() == group2) {
                    practicalGroupsCorrect = true;
                }
            }
        }

        System.out.println("\n===== Test Results =====");

        System.out.println(
                "Total activities: " + activities.size()
        );

        System.out.println(
                "Theory activities: " + theoryCount
        );

        System.out.println(
                "Practical activities: " + practicalCount
        );

        System.out.println(
                "Theory has no group: " + theoryHasNoGroup
        );

        System.out.println(
                "Practical groups assigned: "
                        + practicalGroupsCorrect
        );

        boolean passed =
                activities.size() == 3
                        && theoryCount == 1
                        && practicalCount == 2
                        && theoryHasNoGroup
                        && practicalGroupsCorrect;

        System.out.println("\nTest passed: " + passed);

        if (!passed) {
            throw new AssertionError(
                    "ActivityGenerator test failed!"
            );
        }
    }
}
