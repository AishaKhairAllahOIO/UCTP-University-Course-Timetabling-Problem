package test;
import model.Course;

public class CourseTest {

    public static void main(String[] args) {

        Course course1 =
                new Course("Database Systems", "DB");

        Course course2 =
                new Course(" database   systems ", "DBS");

        Course course3 =
                new Course("Operating Systems", "OS");

        System.out.println(course1.equals(course2));
        System.out.println(course1.equals(course3));

        course1.setCode("DB101");

        System.out.println(course1);
        System.out.println(course2);
    }
}
