
package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CourseOffering {

    private final Course course;
    private final String offeringName;
    private final int sequenceNumber;

    private final int theoryDuration;
    private final int practicalDuration;

    private final List<Teacher> theoryTeachers;
    private final List<Teacher> practicalTeachers;

    private Curriculum curriculum;

    public CourseOffering(
            Course course,
            String offeringName,
            int sequenceNumber,
            int theoryDuration,
            int practicalDuration,
            List<Teacher> theoryTeachers,
            List<Teacher> practicalTeachers) {

        if (course == null) {
            throw new IllegalArgumentException(
                    "Course cannot be null"
            );
        }

        if (sequenceNumber <= 0) {
            throw new IllegalArgumentException(
                    "Sequence number must be positive"
            );
        }

        validateDuration(theoryDuration, "Theory");
        validateDuration(practicalDuration, "Practical");

        this.theoryTeachers =
                validateAndCopyTeachers(theoryTeachers, "Theory");

        this.practicalTeachers =
                validateAndCopyTeachers(practicalTeachers, "Practical");

        validateTeacherSeparation();

        this.course = course;
        this.offeringName = normalizeOptionalName(offeringName);
        this.sequenceNumber = sequenceNumber;

        this.theoryDuration = theoryDuration;
        this.practicalDuration = practicalDuration;
    }

    private void validateDuration(int duration, String type) {
        if (duration != 2 && duration != 3) {
            throw new IllegalArgumentException(
                    type + " duration must be 2 or 3 periods"
            );
        }
    }

    private List<Teacher> validateAndCopyTeachers(
            List<Teacher> teachers,
            String type) {

        if (teachers == null || teachers.isEmpty()) {
            throw new IllegalArgumentException(
                    type + " teachers list cannot be empty"
            );
        }

        List<Teacher> copy = new ArrayList<Teacher>();

        for (Teacher teacher : teachers) {

            if (teacher == null) {
                throw new IllegalArgumentException(
                        type + " teachers list cannot contain null"
                );
            }

            if (copy.contains(teacher)) {
                throw new IllegalArgumentException(
                        "Duplicate teacher in " + type + " teachers list"
                );
            }

            copy.add(teacher);
        }

        return copy;
    }

    private void validateTeacherSeparation() {

        for (Teacher theoryTeacher : theoryTeachers) {

            if (practicalTeachers.contains(theoryTeacher)) {
                throw new IllegalArgumentException(
                        "A teacher cannot be assigned to both theory "
                                + "and practical lists in the same offering"
                );
            }
        }
    }

    private String normalizeOptionalName(String name) {

        if (name == null || name.trim().isEmpty()) {
            return null;
        }

        return name.trim().replaceAll("\\s+", " ");
    }

    public Course getCourse() {
        return course;
    }

    public String getOfferingName() {
        return offeringName;
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public int getTheoryDuration() {
        return theoryDuration;
    }

    public int getPracticalDuration() {
        return practicalDuration;
    }

    public List<Teacher> getTheoryTeachers() {
        return Collections.unmodifiableList(theoryTeachers);
    }

    public List<Teacher> getPracticalTeachers() {
        return Collections.unmodifiableList(practicalTeachers);
    }

    public Curriculum getCurriculum() {
        return curriculum;
    }

    void setCurriculum(Curriculum curriculum) {

        if (curriculum == null) {
            throw new IllegalArgumentException(
                    "Curriculum cannot be null"
            );
        }

        if (this.curriculum != null && this.curriculum != curriculum) {
            throw new IllegalStateException(
                    "This course offering already belongs to another curriculum"
            );
        }

        this.curriculum = curriculum;
    }

    @Override
    public String toString() {

        String result = course.getName()
                + " - Offering " + sequenceNumber;

        if (offeringName != null) {
            result += " (" + offeringName + ")";
        }

        return result;
    }
}
