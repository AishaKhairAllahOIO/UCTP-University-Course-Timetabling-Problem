package model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class Room
{
    private final String name;
    private final RoomType type;
    private final Set<TimeSlot> availableSlots;

    public Room(String name, RoomType type, Set<TimeSlot> availableSlots)
    {

        if (name == null || name.trim().isEmpty())
        {
            throw new IllegalArgumentException("Room name cannot be null or empty");
        }

        if (type == null)
        {
            throw new IllegalArgumentException("Room type cannot be null");
        }

        if (availableSlots == null || availableSlots.isEmpty())
        {
            throw new IllegalArgumentException("Room availability cannot be empty");
        }

        if (availableSlots.contains(null))
        {
            throw new IllegalArgumentException("Available slots cannot contain null");
        }

        this.name = name.trim();
        this.type = type;
        this.availableSlots = new HashSet<TimeSlot>(availableSlots);
    }

    public String getName()
    {
        return name;
    }

    public RoomType getType()
    {
        return type;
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
        return name + " (" + type + ")";
    }
}