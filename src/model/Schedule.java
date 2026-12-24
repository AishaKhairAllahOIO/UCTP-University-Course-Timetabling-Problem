package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Schedule {

    private final Cohort cohort;
    private final List<ScheduledActivity> activities;

    public Schedule(Cohort cohort) {

        if (cohort == null) {
            throw new IllegalArgumentException(
                    "Cohort cannot be null"
            );
        }

        this.cohort = cohort;
        this.activities = new ArrayList<ScheduledActivity>();
    }

    public Cohort getCohort() {
        return cohort;
    }

    public List<ScheduledActivity> getActivities() {
        return Collections.unmodifiableList(activities);
    }

    public void addActivity(ScheduledActivity activity) {

        if (activity == null) {
            throw new IllegalArgumentException(
                    "Scheduled activity cannot be null"
            );
        }

        if (activities.contains(activity)) {
            throw new IllegalArgumentException(
                    "Scheduled activity already exists"
            );
        }

        activities.add(activity);
    }

    @Override
    public String toString() {
        return "Schedule for " + cohort
                + " - Activities: " + activities.size();
    }
}