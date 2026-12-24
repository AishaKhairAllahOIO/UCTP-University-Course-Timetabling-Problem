package result;

import model.Schedule;

import java.util.List;

public class SchedulingResult
{
    private boolean success;
    private List<Schedule> schedules;
    private long executionTime;
    private long visitedStates;
    private long memoryUsed;
}