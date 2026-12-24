
package model;

public class ActivityOption {

    private final DayOfWeek day;
    private final int startPeriod;
    private final Teacher teacher;
    private final Room room;

    public ActivityOption(
            DayOfWeek day,
            int startPeriod,
            Teacher teacher,
            Room room) {

        if (day == null) {
            throw new IllegalArgumentException(
                    "Day cannot be null"
            );
        }

        if (startPeriod < 0 || startPeriod >= 9) {
            throw new IllegalArgumentException(
                    "Start period must be between 0 and 8"
            );
        }

        if (teacher == null) {
            throw new IllegalArgumentException(
                    "Teacher cannot be null"
            );
        }

        if (room == null) {
            throw new IllegalArgumentException(
                    "Room cannot be null"
            );
        }

        this.day = day;
        this.startPeriod = startPeriod;
        this.teacher = teacher;
        this.room = room;
    }

    public DayOfWeek getDay() {
        return day;
    }

    public int getStartPeriod() {
        return startPeriod;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public Room getRoom() {
        return room;
    }

    @Override
    public String toString() {
        return day
                + " - Period " + startPeriod
                + " - " + teacher
                + " - " + room;
    }
}
