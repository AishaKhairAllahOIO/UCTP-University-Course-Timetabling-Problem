package model;

public class FixedActivity
{
    private final DayOfWeek day;
    private final int startPeriod;
    private final int duration;
    private final Teacher teacher;
    private final Room room;

    public FixedActivity(DayOfWeek day, int startPeriod, int duration, Teacher teacher, Room room)
    {
        if (day == null)
        {
            throw new IllegalArgumentException("Day cannot be null");
        }

        if (startPeriod < 0 || startPeriod >= 9)
        {
            throw new IllegalArgumentException("Start period must be between 0 and 8");
        }

        if (duration != 2 && duration != 3)
        {
            throw new IllegalArgumentException("Duration must be 2 or 3 periods");
        }

        if (startPeriod + duration > 9)
        {
            throw new IllegalArgumentException("Activity cannot exceed the daily schedule");
        }

        if (teacher == null)
        {
            throw new IllegalArgumentException("Teacher cannot be null");
        }

        if (room == null)
        {
            throw new IllegalArgumentException("Room cannot be null");
        }

        this.day = day;
        this.startPeriod = startPeriod;
        this.duration = duration;
        this.teacher = teacher;
        this.room = room;
    }

    public DayOfWeek getDay()
    {
        return day;
    }

    public int getStartPeriod()
    {
        return startPeriod;
    }

    public int getDuration()
    {
        return duration;
    }

    public Teacher getTeacher()
    {
        return teacher;
    }

    public Room getRoom()
    {
        return room;
    }

    public int getEndPeriod()
    {
        return startPeriod + duration;
    }
}