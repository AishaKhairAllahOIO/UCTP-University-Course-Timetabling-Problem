
package model;

public class ScheduledActivity {

    private final Activity activity;
    private final ActivityOption option;

    public ScheduledActivity(
            Activity activity,
            ActivityOption option) {

        if (activity == null) {
            throw new IllegalArgumentException(
                    "Activity cannot be null"
            );
        }

        if (option == null) {
            throw new IllegalArgumentException(
                    "Activity option cannot be null"
            );
        }

        if (option.getStartPeriod() + activity.getDuration() > 9) {
            throw new IllegalArgumentException(
                    "Scheduled activity cannot exceed the daily schedule"
            );
        }

        this.activity = activity;
        this.option = option;
    }

    public Activity getActivity() {
        return activity;
    }

    public DayOfWeek getDay() {
        return option.getDay();
    }

    public int getStartPeriod() {
        return option.getStartPeriod();
    }

    public int getEndPeriod() {
        return getStartPeriod() + getDuration();
    }

    public int getDuration() {
        return activity.getDuration();
    }

    public Teacher getTeacher() {
        return option.getTeacher();
    }

    public Room getRoom() {
        return option.getRoom();
    }

    public ActivityOption getOption() {
        return option;
    }

    @Override
    public String toString() {
        return activity + " | " + option;
    }
}
