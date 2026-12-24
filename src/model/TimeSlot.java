package model;

import java.util.Objects;

public class TimeSlot
{
    private final DayOfWeek day;
    private final int period;

    public TimeSlot(DayOfWeek day, int period)
    {
        if (day == null)
        {
            throw new IllegalArgumentException("Day cannot be null");
        }
        if (period < 0 || period >= 9)
        {
            throw new IllegalArgumentException("Period must be between 0 and 8");
        }
        this.day = day;
        this.period = period;
    }

    public DayOfWeek getDay()
    {
        return day;
    }

    public int getPeriod()
    {
        return period;
    }

    @Override
    public boolean equals(Object obj)
    {

        if (this == obj)
        {
            return true;
        }

        if (!(obj instanceof TimeSlot))
        {
            return false;
        }

        TimeSlot other = (TimeSlot) obj;

        return period == other.period && day == other.day;
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(day, period);
    }

    @Override
    public String toString()
    {
        return day + " - Period " + period;
    }
}