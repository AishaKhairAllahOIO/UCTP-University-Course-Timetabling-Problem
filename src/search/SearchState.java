
package search;

import model.Activity;
import model.ScheduledActivity;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class SearchState {

    private final Map<Activity, ScheduledActivity> assignments;

    public SearchState() {
        this.assignments =
                new LinkedHashMap<Activity, ScheduledActivity>();
    }

    public void assign(ScheduledActivity scheduledActivity) {

        if (scheduledActivity == null) {
            throw new IllegalArgumentException(
                    "Scheduled activity cannot be null"
            );
        }

        Activity activity = scheduledActivity.getActivity();

        if (assignments.containsKey(activity)) {
            throw new IllegalStateException(
                    "Activity is already assigned"
            );
        }

        assignments.put(activity, scheduledActivity);
    }

    public ScheduledActivity unassign(Activity activity) {

        if (activity == null) {
            throw new IllegalArgumentException(
                    "Activity cannot be null"
            );
        }

        return assignments.remove(activity);
    }

    public boolean isAssigned(Activity activity) {

        if (activity == null) {
            return false;
        }

        return assignments.containsKey(activity);
    }

    public ScheduledActivity getAssignment(Activity activity) {

        if (activity == null) {
            return null;
        }

        return assignments.get(activity);
    }

    public Collection<ScheduledActivity> getAssignments() {

        return Collections.unmodifiableCollection(
                assignments.values()
        );
    }

    public int size() {
        return assignments.size();
    }

    public boolean isEmpty() {
        return assignments.isEmpty();
    }

    public void clear() {
        assignments.clear();
    }
}
