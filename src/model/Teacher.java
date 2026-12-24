package model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class Teacher
{
    private final String name;
    private final Set<TimeSlot> availableSlots;

    public Teacher(String name, Set<TimeSlot> availableSlots)
    {

        if (name == null || name.trim().isEmpty())
        {
            throw new IllegalArgumentException("Teacher name cannot be null or empty");
        }

        if (availableSlots == null || availableSlots.isEmpty())
        {
            throw new IllegalArgumentException("Teacher availability cannot be empty");
        }

        if (availableSlots.contains(null))
        {
            throw new IllegalArgumentException("Available slots cannot contain null");
        }

        this.name = name.trim();
        this.availableSlots = new HashSet<TimeSlot>(availableSlots);
    }

    public String getName()
    {
        return name;
    }

    public Set<TimeSlot> getAvailableSlots()
    {
        return Collections.unmodifiableSet(availableSlots);
    }

    public boolean isAvailable(TimeSlot timeSlot)
    {
        return availableSlots.contains(timeSlot);
    }

    @Override
    public String toString()
    {
        return name;
    }
}