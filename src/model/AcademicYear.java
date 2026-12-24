package model;

import java.time.LocalDate;
import java.util.Objects;

public class AcademicYear
{
    private final LocalDate startDate;
    private final LocalDate endDate;

    public AcademicYear(LocalDate startDate, LocalDate endDate)
    {
        if (startDate == null || endDate == null)
        {
            throw new IllegalArgumentException("Academic year dates cannot be null");
        }

        if (endDate.isBefore(startDate))
        {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public LocalDate getStartDate()
    {
        return startDate;
    }

    public LocalDate getEndDate()
    {
        return endDate;
    }

    @Override
    public boolean equals(Object obj)
    {

        if (this == obj)
        {
            return true;
        }

        if (!(obj instanceof AcademicYear))
        {
            return false;
        }

        AcademicYear other = (AcademicYear) obj;

        return startDate.equals(other.startDate) && endDate.equals(other.endDate);
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(startDate, endDate);
    }

    @Override
    public String toString()
    {
        return startDate + " / " + endDate;
    }
}