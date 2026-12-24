package problem;

import model.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SchedulingProblem {

    private final List<Cohort> cohorts;
    private final List<FixedActivity> fixedActivities;
    private final List<Teacher> teachers;
    private final List<Room> rooms;
    private final List<Activity> activities;

    private final Map<Activity, List<ActivityOption>> domains;

    public SchedulingProblem(
            List<Cohort> cohorts,
            List<FixedActivity> fixedActivities,
            List<Teacher> teachers,
            List<Room> rooms,
            List<Activity> activities,
            Map<Activity, List<ActivityOption>> domains
    ) {

        this.cohorts = copyList(cohorts, "Cohorts");
        this.fixedActivities = copyList(
                fixedActivities, "Fixed activities"
        );
        this.teachers = copyList(teachers, "Teachers");
        this.rooms = copyList(rooms, "Rooms");
        this.activities = copyList(activities, "Activities");

        if (domains == null) {
            throw new IllegalArgumentException(
                    "Domains cannot be null"
            );
        }

        this.domains = copyDomains(domains);

        validateDomains();
    }

    private <T> List<T> copyList(
            List<T> source,
            String name
    ) {

        if (source == null) {
            throw new IllegalArgumentException(
                    name + " list cannot be null"
            );
        }

        if (source.contains(null)) {
            throw new IllegalArgumentException(
                    name + " list cannot contain null"
            );
        }

        return new ArrayList<T>(source);
    }

    private Map<Activity, List<ActivityOption>> copyDomains(
            Map<Activity, List<ActivityOption>> source
    ) {

        Map<Activity, List<ActivityOption>> copy =
                new HashMap<Activity, List<ActivityOption>>();

        for (Map.Entry<Activity, List<ActivityOption>> entry
                : source.entrySet()) {

            Activity activity = entry.getKey();
            List<ActivityOption> options = entry.getValue();

            if (activity == null) {
                throw new IllegalArgumentException(
                        "Domain activity cannot be null"
                );
            }

            if (options == null) {
                throw new IllegalArgumentException(
                        "Activity domain cannot be null"
                );
            }

            if (options.contains(null)) {
                throw new IllegalArgumentException(
                        "Activity domain cannot contain null options"
                );
            }

            copy.put(
                    activity,
                    new ArrayList<ActivityOption>(options)
            );
        }

        return copy;
    }

    private void validateDomains() {

        for (Activity activity : activities) {

            if (!domains.containsKey(activity)) {
                throw new IllegalArgumentException(
                        "Missing domain for activity: " + activity
                );
            }
        }

        for (Activity activity : domains.keySet()) {

            if (!activities.contains(activity)) {
                throw new IllegalArgumentException(
                        "Domain belongs to an unknown activity"
                );
            }
        }
    }

    public List<Cohort> getCohorts() {
        return Collections.unmodifiableList(cohorts);
    }

    public List<FixedActivity> getFixedActivities() {
        return Collections.unmodifiableList(fixedActivities);
    }

    public List<Teacher> getTeachers() {
        return Collections.unmodifiableList(teachers);
    }

    public List<Room> getRooms() {
        return Collections.unmodifiableList(rooms);
    }

    public List<Activity> getActivities() {
        return Collections.unmodifiableList(activities);
    }

    public Map<Activity, List<ActivityOption>> getDomains() {

        Map<Activity, List<ActivityOption>> copy =
                new HashMap<Activity, List<ActivityOption>>();

        for (Map.Entry<Activity, List<ActivityOption>> entry
                : domains.entrySet()) {

            copy.put(
                    entry.getKey(),
                    Collections.unmodifiableList(entry.getValue())
            );
        }

        return Collections.unmodifiableMap(copy);
    }

    public List<ActivityOption> getDomain(Activity activity) {

        if (activity == null || !domains.containsKey(activity)) {
            throw new IllegalArgumentException(
                    "Activity does not belong to this problem"
            );
        }

        return Collections.unmodifiableList(
                domains.get(activity)
        );
    }
}