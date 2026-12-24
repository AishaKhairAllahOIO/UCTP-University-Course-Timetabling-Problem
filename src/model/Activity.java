package model;

public class Activity {

    private final CourseOffering courseOffering;
    private final ActivityType type;
    private final StudentGroup group;

    public Activity(
            CourseOffering courseOffering,
            ActivityType type,
            StudentGroup group) {

        if (courseOffering == null) {
            throw new IllegalArgumentException(
                    "Course offering cannot be null"
            );
        }

        if (type == null) {
            throw new IllegalArgumentException(
                    "Activity type cannot be null"
            );
        }

        Curriculum curriculum = courseOffering.getCurriculum();

        if (curriculum == null) {
            throw new IllegalStateException(
                    "Course offering must belong to a curriculum "
                            + "before creating activities"
            );
        }

        if (type == ActivityType.THEORY && group != null) {
            throw new IllegalArgumentException(
                    "Theory activity belongs to the whole cohort"
            );
        }

        if (type == ActivityType.PRACTICAL) {

            if (group == null) {
                throw new IllegalArgumentException(
                        "Practical activity must belong to a student group"
                );
            }

            Cohort offeringCohort = curriculum.getCohort();

            if (!offeringCohort.equals(group.getCohort())) {
                throw new IllegalArgumentException(
                        "Practical activity group must belong "
                                + "to the offering's cohort"
                );
            }
        }

        this.courseOffering = courseOffering;
        this.type = type;
        this.group = group;
    }

    public CourseOffering getCourseOffering() {
        return courseOffering;
    }

    public ActivityType getType() {
        return type;
    }

    public StudentGroup getGroup() {
        return group;
    }

    public int getDuration() {
        return type == ActivityType.THEORY
                ? courseOffering.getTheoryDuration()
                : courseOffering.getPracticalDuration();
    }

    @Override
    public String toString() {

        String groupName =
                group == null ? "Whole cohort" : group.getName();

        return courseOffering.getCourse().getName()
                + " - " + type
                + " - " + groupName;
    }
}
