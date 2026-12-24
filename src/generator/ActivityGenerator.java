package generator;

import model.Activity;
import model.ActivityType;
import model.Cohort;
import model.CourseOffering;
import model.Curriculum;
import model.StudentGroup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ActivityGenerator {

    public List<Activity> generateActivities(List<Cohort> cohorts) {

        if (cohorts == null) {
            throw new IllegalArgumentException(
                    "Cohorts list cannot be null"
            );
        }

        List<Activity> activities = new ArrayList<Activity>();

        for (Cohort cohort : cohorts) {

            if (cohort == null) {
                throw new IllegalArgumentException(
                        "Cohorts list cannot contain null"
                );
            }

            Curriculum curriculum = cohort.getCurriculum();

            if (curriculum == null) {
                throw new IllegalStateException(
                        "Every cohort must have a curriculum "
                                + "before generating activities"
                );
            }

            generateActivitiesForCurriculum(
                    curriculum,
                    activities
            );
        }

        return Collections.unmodifiableList(activities);
    }

    private void generateActivitiesForCurriculum(
            Curriculum curriculum,
            List<Activity> activities) {

        List<CourseOffering> offerings =
                curriculum.getCourseOfferings();

        List<StudentGroup> groups =
                curriculum.getCohort().getGroups();

        for (CourseOffering offering : offerings) {

            Activity theoryActivity = new Activity(
                    offering,
                    ActivityType.THEORY,
                    null
            );

            activities.add(theoryActivity);

            for (StudentGroup group : groups) {

                Activity practicalActivity = new Activity(
                        offering,
                        ActivityType.PRACTICAL,
                        group
                );

                activities.add(practicalActivity);
            }
        }
    }
}