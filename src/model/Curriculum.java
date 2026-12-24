
package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Curriculum {

    private final Cohort cohort;
    private final List<CourseOffering> courseOfferings;

    public Curriculum(Cohort cohort) {

        if (cohort == null) {
            throw new IllegalArgumentException(
                    "Cohort cannot be null"
            );
        }

        if (cohort.getCurriculum() != null) {
            throw new IllegalStateException(
                    "This cohort already has a curriculum"
            );
        }

        this.cohort = cohort;
        this.courseOfferings = new ArrayList<CourseOffering>();

        cohort.setCurriculum(this);
    }

    public Cohort getCohort() {
        return cohort;
    }

    public List<CourseOffering> getCourseOfferings() {
        return Collections.unmodifiableList(courseOfferings);
    }

    public void addCourseOffering(CourseOffering offering) {

        if (offering == null) {
            throw new IllegalArgumentException(
                    "Course offering cannot be null"
            );
        }

        if (courseOfferings.contains(offering)) {
            throw new IllegalArgumentException(
                    "This course offering already exists in the curriculum"
            );
        }

        if (offering.getCurriculum() != null
                && offering.getCurriculum() != this) {

            throw new IllegalArgumentException(
                    "This course offering already belongs to another curriculum"
            );
        }

        validateSequenceNumber(offering);

        offering.setCurriculum(this);

        courseOfferings.add(offering);
    }

    private void validateSequenceNumber(CourseOffering newOffering) {

        for (CourseOffering existing : courseOfferings) {

            boolean sameCourse =
                    existing.getCourse().equals(newOffering.getCourse());

            boolean sameSequence =
                    existing.getSequenceNumber()
                            == newOffering.getSequenceNumber();

            if (sameCourse && sameSequence) {
                throw new IllegalArgumentException(
                        "Sequence number already exists for this course "
                                + "in this curriculum"
                );
            }
        }
    }

    @Override
    public String toString() {
        return "Curriculum of " + cohort
                + " - Course offerings: " + courseOfferings.size();
    }
}
