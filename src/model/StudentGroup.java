package model;

import java.util.Objects;

public class StudentGroup
{
    private final String name;
    private Cohort cohort;

    public StudentGroup(String name) {

        if (name == null || name.trim().isEmpty())
        {
            throw new IllegalArgumentException("Group name cannot be null or blank");
        }

        this.name = name;
    }

    public String getName()
    {
        return name;
    }

    public Cohort getCohort()
    {
        return cohort;
    }

    void setCohort(Cohort cohort)
    {
        this.cohort = cohort;
    }

    @Override
    public boolean equals(Object obj)
    {

        if (this == obj)
        {
            return true;
        }

        if (!(obj instanceof StudentGroup))
        {
            return false;
        }

        StudentGroup other = (StudentGroup) obj;

        return name.equals(other.name) && Objects.equals(cohort, other.cohort);
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(name, cohort);
    }

    @Override
    public String toString()
    {
        return name;
    }
}